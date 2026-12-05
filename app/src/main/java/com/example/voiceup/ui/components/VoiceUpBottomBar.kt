package com.example.voiceup.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.ahl.voiceup.R
import com.example.voiceup.data.model.UserRole

sealed class NavigationTab(val route: String, val titleResId: Int, val icon: ImageVector) {
    data object Home : NavigationTab("home", R.string.nav_home, Icons.Default.Home)
    data object MyIssues : NavigationTab("my_issues", R.string.nav_my_issues, Icons.AutoMirrored.Filled.List)
    data object Assigned : NavigationTab("assigned", R.string.nav_assigned, Icons.AutoMirrored.Filled.Assignment)
    data object Profile : NavigationTab("profile", R.string.nav_profile, Icons.Default.Person)
}

@Composable
fun VoiceUpBottomBar(
    currentRoute: String,
    userRole: UserRole,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = when (userRole) {
        UserRole.EMPLOYEE -> listOf(
            NavigationTab.Home,
            NavigationTab.MyIssues,
            NavigationTab.Profile
        )
        UserRole.RESOLVER -> listOf(
            NavigationTab.Home,
            NavigationTab.Assigned,
            NavigationTab.MyIssues,
            NavigationTab.Profile
        )
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        tabs.forEach { tab ->
            val isSelected = currentRoute == tab.route
            val localizedTitle = stringResource(tab.titleResId)
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = localizedTitle
                    )
                },
                label = { Text(text = localizedTitle) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            )
        }
    }
}
