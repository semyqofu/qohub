package com.semyqofu.qohub.data.install

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.semyqofu.qohub.data.model.StoreApp

data class InstalledPackageMeta(
    val packageName: String,
    val versionName: String,
    val versionCode: Long
)

class InstalledAppsMonitor(private val context: Context) {

    fun getInstalledMeta(packageId: String?): InstalledPackageMeta? {
        if (packageId.isNullOrBlank()) return null
        val pm = context.packageManager
        val info = getPackageInfoSafe(pm, packageId)
            ?: return null
        return InstalledPackageMeta(
            packageName = packageId,
            versionName = info.versionName ?: "0.0.0",
            versionCode = PackageInfoCompat.getLongVersionCode(info)
        )
    }

    fun enrichWithInstalledState(apps: List<StoreApp>): List<StoreApp> {
        return apps.map { app ->
            val meta = getInstalledMeta(app.packageId)
            app.copy(
                installedVersion = meta?.versionName,
                installedVersionCode = meta?.versionCode
            )
        }
    }

    fun launchApp(packageId: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageId) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun requestUninstall(packageId: String): Boolean {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageId")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppSystemSettings(packageId: String): Boolean {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageId")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun getPackageInfoSafe(pm: PackageManager, packageId: String): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageId, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageId, 0)
            }
        }.getOrNull()
    }
}
