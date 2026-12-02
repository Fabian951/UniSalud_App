
package com.example.unisalud_app.util

import android.content.Context

object AppSettingsManager {

    private const val PREFS_NAME = "unisalud_app_settings"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"
    private const val KEY_DARK_MODE = "dark_mode_enabled"

    fun areNotificationsEnabled(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_NOTIFICATIONS, true)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        getPreferences(context).edit()
            .putBoolean(KEY_NOTIFICATIONS, enabled)
            .apply()
    }

    fun isDarkModeEnabled(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkModeEnabled(context: Context, enabled: Boolean) {
        getPreferences(context).edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }

    private fun getPreferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
