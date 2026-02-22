package com.womensafety.app

import android.content.Context
import android.content.SharedPreferences

object SharedPrefsHelper {
    private const val PREF_NAME = "WomenSafetyPrefs"
    private const val KEY_EMERGENCY_PHONE = "emergency_phone"
    private const val KEY_LANGUAGE = "voice_language"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveEmergencyPhone(context: Context, phone: String) {
        getPrefs(context).edit().putString(KEY_EMERGENCY_PHONE, phone).apply()
    }

    fun getEmergencyPhone(context: Context): String {
        return getPrefs(context).getString(KEY_EMERGENCY_PHONE, "") ?: ""
    }

    fun saveLanguage(context: Context, langCode: String) {
        getPrefs(context).edit().putString(KEY_LANGUAGE, langCode).apply()
    }

    fun getLanguage(context: Context): String {
        return getPrefs(context).getString(KEY_LANGUAGE, "en-US") ?: "en-US"
    }
}
