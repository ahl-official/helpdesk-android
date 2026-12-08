package com.ahl.helpdesk

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.content.ContextCompat
import com.ahl.helpdesk.data.api.NetworkClient
import com.ahl.helpdesk.data.repository.AhlAuthRepository
import com.ahl.helpdesk.navigation.HelpDeskNavGraph
import com.ahl.helpdesk.notifications.HelpDeskNotificationHelper
import com.ahl.helpdesk.ui.language.LanguageState
import com.ahl.helpdesk.ui.theme.ThemeState
import com.ahl.helpdesk.ui.theme.HelpDeskTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val pendingIssueIdFlow = MutableStateFlow<String?>(null)

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLinkIssueId(intent)
    }

    private fun extractDeepLinkIssueId(intent: Intent?) {
        val issueId = intent?.getStringExtra(HelpDeskNotificationHelper.EXTRA_ISSUE_ID)
        if (!issueId.isNullOrBlank()) {
            pendingIssueIdFlow.value = issueId
        }
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize AHL Network Client, Prefs, LanguageState, and Notification Channels safely
        try {
            NetworkClient.init(applicationContext)
            AhlAuthRepository.initPrefs(applicationContext)
            LanguageState.init(applicationContext)
            HelpDeskNotificationHelper.createNotificationChannels(applicationContext)
        } catch (_: Exception) {}

        extractDeepLinkIssueId(intent)
        ensureNotificationPermission()

        enableEdgeToEdge()
        setContent {
            val userThemePref by ThemeState.userThemePreference.collectAsState()
            val isSystemDark = isSystemInDarkTheme()
            val isDarkTheme = userThemePref ?: isSystemDark
            val pendingIssueId by pendingIssueIdFlow.collectAsState()
            val currentUser by AhlAuthRepository.currentUser.collectAsState()

            val currentLang by LanguageState.currentLanguage.collectAsState()
            val localizedContext = LanguageState.getLocalizedContext(LocalContext.current, currentLang)

            LaunchedEffect(Unit) {
                try {
                    // Restore session from persistent ahl_session cookie & local cache
                    AhlAuthRepository.restoreSession()
                } catch (_: Exception) {}
            }

            LaunchedEffect(currentUser?.id) {
                if (currentUser != null) {
                    HelpDeskNotificationHelper.registerCurrentFcmToken(applicationContext)
                }
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                HelpDeskTheme(darkTheme = isDarkTheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        HelpDeskNavGraph(
                            pendingIssueId = pendingIssueId,
                            onConsumePendingIssue = { pendingIssueIdFlow.value = null }
                        )
                    }
                }
            }
        }
    }
}
