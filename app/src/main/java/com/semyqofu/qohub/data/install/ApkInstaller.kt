package com.semyqofu.qohub.data.install

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.semyqofu.qohub.data.model.CachedApk
import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.EnglishStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

sealed interface InstallLaunchResult {
    data object Launched : InstallLaunchResult
    data object NeedsPermission : InstallLaunchResult
    data class Error(val message: String) : InstallLaunchResult
}

class ApkInstaller(
    private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    private val apkDir: File
        get() = File(context.cacheDir, "apks").apply { mkdirs() }

    private val activeCalls = ConcurrentHashMap<String, Call>()

    fun buildFileName(repoName: String, releaseTag: String, assetName: String): String {
        val safeRepo = repoName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val safeTag = releaseTag.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val base = if (assetName.endsWith(".apk", ignoreCase = true)) {
            "$safeRepo-$safeTag.apk"
        } else {
            "$safeRepo-$safeTag-$assetName.apk"
        }
        return base
    }

    fun getCachedApkFile(repoName: String, releaseTag: String, assetName: String): File? {
        val file = File(apkDir, buildFileName(repoName, releaseTag, assetName))
        return file.takeIf { it.exists() && it.length() > 1024L }
    }

    suspend fun downloadApk(
        appId: String,
        repoName: String,
        releaseTag: String,
        assetName: String,
        downloadUrl: String,
        expectedSize: Long,
        strings: AppStrings = EnglishStrings,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val targetFile = File(apkDir, buildFileName(repoName, releaseTag, assetName))
        val partFile = File(apkDir, "${targetFile.name}.part")
        if (partFile.exists()) partFile.delete()

        val request = Request.Builder()
            .url(downloadUrl)
            .header("User-Agent", "qohub-android/1.0")
            .build()

        val call = okHttpClient.newCall(request)
        activeCalls[appId] = call

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException(strings.failedDownloadHttp(response.code))
                }
                val body = response.body
                val totalBytes = body.contentLength().takeIf { it > 0L } ?: expectedSize

                body.byteStream().use { input ->
                    partFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var bytesReadTotal = 0L
                        var lastEmitTime = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesReadTotal += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 80L || bytesReadTotal == totalBytes) {
                                lastEmitTime = now
                                onProgress(bytesReadTotal, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }
            Result.success(targetFile)
        } catch (e: CancellationException) {
            partFile.delete()
            throw e
        } catch (e: Exception) {
            partFile.delete()
            if (call.isCanceled()) {
                Result.failure(CancellationException(strings.downloadCancelledShort))
            } else {
                Result.failure(e)
            }
        } finally {
            activeCalls.remove(appId)
        }
    }

    fun cancelDownload(appId: String) {
        activeCalls.remove(appId)?.cancel()
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchInstaller(
        apkFile: File,
        strings: AppStrings = EnglishStrings
    ): InstallLaunchResult {
        if (!apkFile.exists()) {
            return InstallLaunchResult.Error(strings.apkFileNotFound)
        }
        if (!canRequestPackageInstalls()) {
            return InstallLaunchResult.NeedsPermission
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            InstallLaunchResult.Launched
        }.getOrElse {
            InstallLaunchResult.Error(strings.failedOpenInstaller(it.localizedMessage ?: "error"))
        }
    }

    fun listCachedApks(): List<CachedApk> {
        val files = apkDir.listFiles()?.filter { it.isFile && it.name.endsWith(".apk", ignoreCase = true) }
            ?: return emptyList()
        return files
            .sortedByDescending { it.lastModified() }
            .map { f ->
                val stem = f.name.removeSuffix(".apk")
                val dashIdx = stem.indexOf('-')
                val repoName = if (dashIdx > 0) stem.substring(0, dashIdx) else stem
                val tag = if (dashIdx > 0 && dashIdx < stem.length - 1) stem.substring(dashIdx + 1) else ""
                CachedApk(
                    fileName = f.name,
                    filePath = f.absolutePath,
                    repoName = repoName,
                    releaseTag = tag,
                    sizeBytes = f.length(),
                    lastModified = f.lastModified()
                )
            }
    }

    fun deleteCachedApk(filePath: String) {
        runCatching { File(filePath).delete() }
    }

    fun deleteCachedApksForRepo(repoName: String) {
        val prefix = repoName.replace(Regex("[^A-Za-z0-9._-]"), "_") + "-"
        apkDir.listFiles()?.filter { it.name.startsWith(prefix, ignoreCase = true) }?.forEach {
            runCatching { it.delete() }
        }
    }

    fun clearAllCachedApks(): Long {
        var freed = 0L
        apkDir.listFiles()?.forEach { file ->
            freed += file.length()
            runCatching { file.delete() }
        }
        return freed
    }

    fun totalCachedApksBytes(): Long {
        return apkDir.listFiles()?.sumOf { it.length() } ?: 0L
    }
}
