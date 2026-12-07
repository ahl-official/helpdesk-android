package com.example.voiceup.ui.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.voiceup.data.model.User
import com.example.voiceup.data.repository.AhlGrievanceRepository
import com.example.voiceup.ui.components.EmptyState
import com.example.voiceup.ui.components.GrievanceCard
import com.example.voiceup.ui.components.GrievanceStatusType
import com.example.voiceup.ui.components.VoiceUpTopBar
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import com.example.voiceup.ui.theme.VoiceUpPrimary
import kotlinx.coroutines.launch

@Composable
fun MyIssuesScreen(
    user: User,
    onIssueClick: (issueId: String) -> Unit
) {
    LaunchedEffect(user.id) {
        AhlGrievanceRepository.fetchMyIssues()
    }

    val grievances by AhlGrievanceRepository.grievancesFlow.collectAsState()
    val errorMessage by AhlGrievanceRepository.errorMessage.collectAsState()

    val myIssues = grievances.filter { it.creatorId == user.id || it.creatorId == "unknown" }
    val openIssues = myIssues.filter { it.status != GrievanceStatusType.CLOSED }
    val closedIssues = myIssues.filter { it.status == GrievanceStatusType.CLOSED }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            VoiceUpTopBar(title = "My Issues")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusError,
                    modifier = Modifier.padding(Dimensions.SpaceMD)
                )
            }

            // 2 Simple Tabs: Open and Closed linked to HorizontalPager
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = VoiceUpPrimary
            ) {
                Tab(
                    selected = pagerState.currentPage == 0,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    },
                    text = {
                        Text(
                            text = "Open (${openIssues.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
                Tab(
                    selected = pagerState.currentPage == 1,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(1)
                        }
                    },
                    text = {
                        Text(
                            text = "Closed (${closedIssues.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

            // HorizontalPager enables swipe gesture between Open and Closed sections
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val currentList = if (page == 0) openIssues else closedIssues

                if (currentList.isEmpty()) {
                    EmptyState(
                        title = if (page == 0) "No Open Issues" else "No Closed Issues",
                        message = if (page == 0) "You have no pending issues." else "You have no closed issues."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Dimensions.ScreenMargin)
                    ) {
                        items(currentList, key = { it.id }) { grievance ->
                            GrievanceCard(
                                title = grievance.title,
                                dateText = grievance.createdAtText,
                                status = grievance.status,
                                priorityText = "${grievance.priority.label} (${grievance.slaHours}h)",
                                resolutionDeadline = grievance.effectiveDeadline ?: grievance.resolutionDeadline,
                                slaTimerState = grievance.slaTimerState,
                                slaRemainingSeconds = grievance.slaRemainingSeconds,
                                onClick = { onIssueClick(grievance.id) },
                                modifier = Modifier.padding(vertical = Dimensions.SpaceXXS)
                            )
                        }
                    }
                }
            }
        }
    }
}
