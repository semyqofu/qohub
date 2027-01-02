package com.semyqofu.qohub.data.remote

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.semyqofu.qohub.data.model.GitHubUser
import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.EnglishStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

data class DeviceCodeResponse(
    @SerializedName("device_code") val deviceCode: String = "",
    @SerializedName("user_code") val userCode: String = "",
    @SerializedName("verification_uri") val verificationUri: String = "https://github.com/login/device",
    @SerializedName("expires_in") val expiresIn: Int = 900,
    @SerializedName("interval") val interval: Int = 5,
    @SerializedName("error") val error: String? = null,
    @SerializedName("error_description") val errorDescription: String? = null
)

data class AccessTokenResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("token_type") val tokenType: String? = null,
    @SerializedName("scope") val scope: String? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("error_description") val errorDescription: String? = null,
    @SerializedName("interval") val interval: Int? = null
)

class GitHubOAuthDeviceClient(
    private val client: OkHttpClient,
    private val gson: Gson = Gson()
) {

    suspend fun requestDeviceCode(
        clientId: String,
        scope: String = "read:user",
        strings: AppStrings = EnglishStrings
    ): DeviceCodeResponse = withContext(Dispatchers.IO) {
        val cleanId = clientId.trim()
        if (cleanId.isEmpty()) {
            throw IOException(strings.oauthMissingClientId)
        }
        val body = FormBody.Builder()
            .add("client_id", cleanId)
            .add("scope", scope)
            .build()

        val request = Request.Builder()
            .url("https://github.com/login/device/code")
            .header("Accept", "application/json")
            .header("User-Agent", "qohub-android/1.0")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body.string()
            val parsed = runCatching { gson.fromJson(raw, DeviceCodeResponse::class.java) }.getOrNull()
            if (!response.isSuccessful) {
                val msg = parsed?.errorDescription?.takeIf { it.isNotBlank() }
                    ?: parsed?.error?.takeIf { it.isNotBlank() }
                    ?: strings.oauthRequestFailed(response.code)
                throw IOException(msg)
            }
            if (parsed == null || parsed.deviceCode.isBlank() || parsed.userCode.isBlank()) {
                val msg = parsed?.errorDescription?.takeIf { it.isNotBlank() }
                    ?: strings.oauthDeviceFlowDisabled
                throw IOException(msg)
            }
            parsed
        }
    }

    suspend fun pollForAccessToken(
        clientId: String,
        deviceCode: String,
        initialIntervalSeconds: Int,
        expiresInSeconds: Int,
        strings: AppStrings = EnglishStrings
    ): String {
        val deadline = System.currentTimeMillis() + expiresInSeconds * 1000L
        var intervalMs = initialIntervalSeconds.coerceAtLeast(5) * 1000L
        var consecutiveNetworkErrors = 0

        while (System.currentTimeMillis() < deadline) {
            delay(intervalMs)
            val resp = try {
                withContext(Dispatchers.IO) {
                    val body = FormBody.Builder()
                        .add("client_id", clientId.trim())
                        .add("device_code", deviceCode)
                        .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                        .build()

                    val request = Request.Builder()
                        .url("https://github.com/login/oauth/access_token")
                        .header("Accept", "application/json")
                        .header("User-Agent", "qohub-android/1.0")
                        .post(body)
                        .build()

                    client.newCall(request).execute().use { response ->
                        val raw = response.body.string()
                        if (!response.isSuccessful) {
                            throw IOException(strings.oauthRequestFailed(response.code))
                        }
                        gson.fromJson(raw, AccessTokenResponse::class.java)
                    }
                }
            } catch (e: IOException) {
                consecutiveNetworkErrors++
                if (consecutiveNetworkErrors >= 6) throw e
                continue
            }

            consecutiveNetworkErrors = 0

            if (!resp.accessToken.isNullOrBlank()) {
                return resp.accessToken
            }

            when (resp.error) {
                "authorization_pending" -> continue
                "slow_down" -> {
                    intervalMs = resp.interval?.coerceAtLeast(5)?.times(1000L)
                        ?: (intervalMs + 5_000L)
                }
                "expired_token" -> throw IOException(strings.oauthCodeExpired)
                "access_denied" -> throw IOException(strings.oauthAccessDenied)
                else -> {
                    val desc = resp.errorDescription?.takeIf { it.isNotBlank() }
                        ?: resp.error
                        ?: strings.oauthUnknownError
                    throw IOException(desc)
                }
            }
        }

        throw IOException(strings.oauthCodeExpired)
    }

    suspend fun fetchAuthenticatedUser(
        accessToken: String,
        strings: AppStrings = EnglishStrings
    ): GitHubUser = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.github.com/user")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "qohub-android/1.0")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("Authorization", "Bearer ${accessToken.trim()}")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException(strings.githubApiHttpError(response.code))
            }
            gson.fromJson(response.body.string(), GitHubUser::class.java)
        }
    }
}
