package com.example.voiceup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.voiceup.data.api.NetworkClient
import com.example.voiceup.data.repository.AhlAuthRepository
import com.example.voiceup.navigation.VoiceUpNavGraph
import com.example.voiceup.ui.language.LanguageState
import com.example.voiceup.ui.theme.ThemeState
import com.example.voiceup.ui.theme.VoiceUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize AHL Network Client, Prefs, and LanguageState safely
        try {
            NetworkClient.init(applicationContext)
            AhlAuthRepository.initPrefs(applicationContext)
            LanguageState.init(applicationContext)
        } catch (_: Exception) {}

        enableEdgeToEdge()
        setContent {
            val userThemePref by ThemeState.userThemePreference.collectAsState()
            val isSystemDark = isSystemInDarkTheme()
            val isDarkTheme = userThemePref ?: isSystemDark

            val currentLang by LanguageState.currentLanguage.collectAsState()
            val localizedContext = LanguageState.getLocalizedContext(LocalContext.current, currentLang)

            LaunchedEffect(Unit) {
                try {
                    // Restore session from persistent ahl_session cookie & local cache
                    AhlAuthRepository.restoreSession()
                } catch (_: Exception) {}
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                VoiceUpTheme(darkTheme = isDarkTheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        VoiceUpNavGraph()
                    }
                }
            }
        }
    }
}
