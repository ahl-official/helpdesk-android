package com.example.voiceup.ui.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ThemeState {
    private val _userThemePreference = MutableStateFlow<Boolean?>(null) // null = system default
    val userThemePreference: StateFlow<Boolean?> = _userThemePreference.asStateFlow()

    fun toggleTheme(isCurrentlyDark: Boolean) {
        _userThemePreference.value = !isCurrentlyDark
    }

    fun setTheme(isDark: Boolean) {
        _userThemePreference.value = isDark
    }
}
