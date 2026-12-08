package com.ahl.helpdesk.ui.grievance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ahl.helpdesk.ui.components.HelpDeskPrimaryButton
import com.ahl.helpdesk.ui.theme.CodeMonoStyle
import com.ahl.helpdesk.ui.theme.Dimensions
import com.ahl.helpdesk.ui.theme.StatusSuccess
import com.ahl.helpdesk.ui.theme.HelpDeskTextBodyLight
import com.ahl.helpdesk.ui.theme.HelpDeskTextHeadingLight
import com.ahl.helpdesk.ui.theme.HelpDeskTextMutedLight

@Composable
fun SubmissionSuccessScreen(
    issueId: String,
    onDoneClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(Dimensions.ScreenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = StatusSuccess,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

        Text(
            text = "Issue Submitted",
            style = MaterialTheme.typography.headlineLarge,
            color = HelpDeskTextHeadingLight
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))

        Text(
            text = "Your issue has been submitted to Amit Gade (HR).",
            style = MaterialTheme.typography.bodyMedium,
            color = HelpDeskTextBodyLight
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

        Text(
            text = "Reference ID: $issueId",
            style = CodeMonoStyle.copy(fontSize = androidx.compose.ui.unit.TextUnit.Unspecified),
            color = HelpDeskTextMutedLight
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceXL))

        HelpDeskPrimaryButton(
            text = "Done",
            onClick = onDoneClick
        )
    }
}
