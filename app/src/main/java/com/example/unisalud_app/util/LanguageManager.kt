
package com.example.unisalud_app.util

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LanguageManager {

    private const val PREFS_NAME = "unisalud_preferences"
    private const val LANGUAGE_KEY = "app_language"

    fun wrap(context: Context): Context {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val language = preferences.getString(LANGUAGE_KEY, "es") ?: "es"
        val locale = Locale.forLanguageTag(language)

        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }

    fun changeLanguage(context: Context, language: String) {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val currentLanguage = getSelectedLanguage(context)

        if (currentLanguage == language) return

        preferences.edit()
            .putString(LANGUAGE_KEY, language)
            .apply()

        (context as? Activity)?.recreate()
    }

    fun getSelectedLanguage(context: Context): String {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return preferences.getString(LANGUAGE_KEY, "es") ?: "es"
    }
}
