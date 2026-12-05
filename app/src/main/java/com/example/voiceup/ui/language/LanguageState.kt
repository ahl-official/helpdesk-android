package com.example.voiceup.ui.language

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SupportedLanguage(
    val code: String,
    val displayName: String
)

object LanguageState {
    val languages = listOf(
        SupportedLanguage("en", "English"),
        SupportedLanguage("hi", "Hindi (हिंदी)"),
        SupportedLanguage("mr", "Marathi (मराठी)")
    )

    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("voiceup_lang_prefs", Context.MODE_PRIVATE)
            val savedLang = prefs?.getString("lang_code", "en") ?: "en"
            _currentLanguage.value = savedLang
        }
    }

    fun setLanguage(languageCode: String) {
        _currentLanguage.value = languageCode
        prefs?.edit()?.putString("lang_code", languageCode)?.apply()
    }

    fun getDisplayName(code: String): String {
        return languages.firstOrNull { it.code == code }?.displayName ?: "English"
    }

    fun getLocalizedContext(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}
