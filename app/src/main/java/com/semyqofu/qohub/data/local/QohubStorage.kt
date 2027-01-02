package com.semyqofu.qohub.data.local

import android.content.Context
import com.google.gson.Gson
import com.semyqofu.qohub.data.model.CachedCatalog
import com.semyqofu.qohub.data.model.StoreSettings
import com.semyqofu.qohub.ui.i18n.AppLanguage

class QohubStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadSettings(): StoreSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return StoreSettings()
        return runCatching {
            val parsed = gson.fromJson(raw, StoreSettings::class.java) ?: return@runCatching StoreSettings()
            // Guard against missing fields from older cached JSON versions
            @Suppress("SENSELESS_COMPARISON")
            var sanitized = if (parsed.language == null) parsed.copy(language = AppLanguage.SYSTEM) else parsed
            @Suppress("SENSELESS_COMPARISON")
            if (sanitized.githubOAuthClientId == null) sanitized = sanitized.copy(githubOAuthClientId = "")
            @Suppress("SENSELESS_COMPARISON")
            if (sanitized.githubToken == null) sanitized = sanitized.copy(githubToken = "")
            sanitized
        }.getOrDefault(StoreSettings())
    }

    fun saveSettings(settings: StoreSettings) {
        prefs.edit().putString(KEY_SETTINGS, gson.toJson(settings)).apply()
    }

    fun loadCatalog(): CachedCatalog? {
        val raw = prefs.getString(KEY_CATALOG, null) ?: return null
        return runCatching {
            gson.fromJson(raw, CachedCatalog::class.java)
        }.getOrNull()
    }

    fun saveCatalog(catalog: CachedCatalog) {
        prefs.edit().putString(KEY_CATALOG, gson.toJson(catalog)).apply()
    }

    fun clearCatalogCache() {
        prefs.edit().remove(KEY_CATALOG).apply()
    }

    companion object {
        private const val PREFS_NAME = "qohub_prefs"
        private const val KEY_SETTINGS = "store_settings"
        private const val KEY_CATALOG = "cached_catalog"
    }
}
