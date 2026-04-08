package com.example.screenshooter.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.screenshooter.model.Settings

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("screenshooter_prefs", Context.MODE_PRIVATE)

    fun getSettings(): Settings = Settings(
        serverUrl = prefs.getString(KEY_SERVER_URL, "") ?: "",
        intervalMs = prefs.getLong(KEY_INTERVAL_MS, 1500L),
        targetUrl = prefs.getString(KEY_TARGET_URL, "about:blank") ?: "about:blank"
    )

    fun saveSettings(settings: Settings) {
        prefs.edit()
            .putString(KEY_SERVER_URL, settings.serverUrl)
            .putLong(KEY_INTERVAL_MS, settings.intervalMs)
            .putString(KEY_TARGET_URL, settings.targetUrl)
            .apply()
    }

    companion object {
        private const val KEY_SERVER_URL = "server_url"
        private const val KEY_INTERVAL_MS = "interval_ms"
        private const val KEY_TARGET_URL = "target_url"
    }
}
