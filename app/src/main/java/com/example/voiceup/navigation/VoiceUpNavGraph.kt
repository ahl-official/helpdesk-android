package com.example.voiceup.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.voiceup.data.model.UserRole
import com.example.voiceup.data.repository.AhlAuthRepository
import com.example.voiceup.ui.auth.SignInScreen
import com.example.voiceup.ui.components.NavigationTab
import com.example.voiceup.ui.components.VoiceUpBottomBar
import com.example.voiceup.ui.employee.EmployeeHomeScreen
import com.example.voiceup.ui.employee.MyIssuesScreen
import com.example.voiceup.ui.grievance.IssueDetailScreen
import com.example.voiceup.ui.grievance.RaiseIssueScreen
import com.example.voiceup.ui.grievance.SubmissionSuccessScreen
import com.example.voiceup.ui.notifications.NotificationsScreen
import com.example.voiceup.ui.profile.ProfileScreen
import com.example.voiceup.ui.resolver.AssignedQueueScreen
import com.example.voiceup.ui.resolver.ProvideSolutionScreen
import com.example.voiceup.ui.resolver.ResolverHomeScreen

@Composable
fun VoiceUpNavGraph(
    navController: NavHostController = rememberNavController(),
    pendingIssueId: String? = null,
    onConsumePendingIssue: () -> Unit = {}
) {
    val currentUser by AhlAuthRepository.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val user = currentUser
    val userRole = user?.role ?: UserRole.EMPLOYEE

    // Reactively navigate based on session authentication state & notification deep link
    LaunchedEffect(currentUser, pendingIssueId) {
        val activeRoute = navController.currentDestination?.route
        if (currentUser != null) {
            val targetHome = if (currentUser?.role == UserRole.RESOLVER) NavRoutes.RESOLVER_HOME else NavRoutes.EMPLOYEE_HOME
            if (activeRoute == NavRoutes.SIGN_IN || activeRoute == null) {
                navController.navigate(targetHome) {
                    popUpTo(NavRoutes.SIGN_IN) { inclusive = true }
                }
            }
            if (!pendingIssueId.isNullOrBlank()) {
                navController.navigate(NavRoutes.createIssueDetailRoute(pendingIssueId)) {
                    launchSingleTop = true
                }
                onConsumePendingIssue()
            }
        } else {
            if (activeRoute != NavRoutes.SIGN_IN && activeRoute != null) {
                navController.navigate(NavRoutes.SIGN_IN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val showBottomBar = currentRoute in listOf(
        NavRoutes.EMPLOYEE_HOME,
        NavRoutes.RESOLVER_HOME,
        NavRoutes.MY_ISSUES,
        NavRoutes.ASSIGNED_ISSUES,
        NavRoutes.PROFILE
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                VoiceUpBottomBar(
                    currentRoute = currentRoute ?: "",
                    userRole = userRole,
                    onTabSelected = { tab ->
                        val targetRoute = when (tab) {
                            NavigationTab.Home -> if (userRole == UserRole.RESOLVER) NavRoutes.RESOLVER_HOME else NavRoutes.EMPLOYEE_HOME
                            NavigationTab.MyIssues -> NavRoutes.MY_ISSUES
                            NavigationTab.Assigned -> NavRoutes.ASSIGNED_ISSUES
                            NavigationTab.Profile -> NavRoutes.PROFILE
                        }

                        if (currentRoute != targetRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = (targetRoute != NavRoutes.EMPLOYEE_HOME && targetRoute != NavRoutes.RESOLVER_HOME)
                                }
                                launchSingleTop = true
                                restoreState = (targetRoute != NavRoutes.EMPLOYEE_HOME && targetRoute != NavRoutes.RESOLVER_HOME)
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.SIGN_IN,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.SIGN_IN) {
                SignInScreen(
                    onSignInSuccess = {
                        val role = AhlAuthRepository.currentUser.value?.role ?: UserRole.EMPLOYEE
                        val target = if (role == UserRole.RESOLVER) NavRoutes.RESOLVER_HOME else NavRoutes.EMPLOYEE_HOME
                        navController.navigate(target) {
                            popUpTo(NavRoutes.SIGN_IN) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.EMPLOYEE_HOME) {
                val activeUser = currentUser
                if (activeUser != null) {
                    EmployeeHomeScreen(
                        user = activeUser,
                        onRaiseIssueClick = { navController.navigate(NavRoutes.RAISE_ISSUE) },
                        onMyIssuesClick = { navController.navigate(NavRoutes.MY_ISSUES) },
                        onNotificationsClick = { navController.navigate(NavRoutes.NOTIFICATIONS) },
                        onIssueClick = { issueId ->
                            navController.navigate(NavRoutes.createIssueDetailRoute(issueId))
                        }
                    )
                }
            }

            composable(NavRoutes.RESOLVER_HOME) {
                val activeUser = currentUser
                if (activeUser != null) {
                    ResolverHomeScreen(
                        user = activeUser,
                        onAssignedQueueClick = { navController.navigate(NavRoutes.ASSIGNED_ISSUES) },
                        onRaiseIssueClick = { navController.navigate(NavRoutes.RAISE_ISSUE) },
                        onNotificationsClick = { navController.navigate(NavRoutes.NOTIFICATIONS) },
                        onIssueClick = { issueId ->
                            navController.navigate(NavRoutes.createIssueDetailRoute(issueId))
                        }
                    )
                }
            }

            composable(NavRoutes.RAISE_ISSUE) {
                val activeUser = currentUser
                if (activeUser != null) {
                    RaiseIssueScreen(
                        user = activeUser,
                        onBackClick = { navController.popBackStack() },
                        onSubmitSuccess = { issueId ->
                            navController.navigate(NavRoutes.createSubmissionSuccessRoute(issueId)) {
                                popUpTo(NavRoutes.RAISE_ISSUE) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(NavRoutes.SUBMISSION_SUCCESS) { backStackEntry ->
                val issueId = backStackEntry.arguments?.getString("issueId") ?: ""
                SubmissionSuccessScreen(
                    issueId = issueId,
                    onDoneClick = {
                        val role = currentUser?.role ?: UserRole.EMPLOYEE
                        val target = if (role == UserRole.RESOLVER) NavRoutes.RESOLVER_HOME else NavRoutes.EMPLOYEE_HOME
                        navController.navigate(target) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                        }
                    }
                )
            }

            composable(NavRoutes.MY_ISSUES) {
                val activeUser = currentUser
                if (activeUser != null) {
                    MyIssuesScreen(
                        user = activeUser,
                        onIssueClick = { issueId ->
                            navController.navigate(NavRoutes.createIssueDetailRoute(issueId))
                        }
                    )
                }
            }

            composable(NavRoutes.ASSIGNED_ISSUES) {
                val activeUser = currentUser
                if (activeUser != null) {
                    AssignedQueueScreen(
                        user = activeUser,
                        onIssueClick = { issueId ->
                            navController.navigate(NavRoutes.createIssueDetailRoute(issueId))
                        }
                    )
                }
            }

            composable(NavRoutes.ISSUE_DETAIL) { backStackEntry ->
                val issueId = backStackEntry.arguments?.getString("issueId") ?: ""
                val activeUser = currentUser
                if (activeUser != null) {
                    IssueDetailScreen(
                        issueId = issueId,
                        currentUser = activeUser,
                        onBackClick = { navController.popBackStack() },
                        onProvideSolutionClick = { id ->
                            navController.navigate(NavRoutes.createProvideSolutionRoute(id))
                        }
                    )
                }
            }

            composable(NavRoutes.PROVIDE_SOLUTION) { backStackEntry ->
                val issueId = backStackEntry.arguments?.getString("issueId") ?: ""
                val activeUser = currentUser
                if (activeUser != null) {
                    ProvideSolutionScreen(
                        issueId = issueId,
                        user = activeUser,
                        onBackClick = { navController.popBackStack() },
                        onSolutionSubmitted = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(NavRoutes.PROFILE) {
                val activeUser = currentUser
                if (activeUser != null) {
                    ProfileScreen(
                        user = activeUser,
                        onLogoutClick = {
                            navController.navigate(NavRoutes.SIGN_IN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(NavRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    onBackClick = { navController.popBackStack() },
                    onNotificationClick = { targetGrievanceId ->
                        if (!targetGrievanceId.isNullOrEmpty()) {
                            navController.navigate(NavRoutes.createIssueDetailRoute(targetGrievanceId))
                        }
                    }
                )
            }
        }
    }
}
