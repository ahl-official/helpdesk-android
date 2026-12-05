package com.example.voiceup.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.VoiceUpTextBodyLight
import com.example.voiceup.ui.theme.VoiceUpTextHeadingLight
import com.example.voiceup.ui.theme.VoiceUpTextMutedLight

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Inbox,
    actionButton: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.SpaceXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VoiceUpTextMutedLight,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = VoiceUpTextHeadingLight
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = VoiceUpTextBodyLight
        )

        if (actionButton != null) {
            Spacer(modifier = Modifier.height(Dimensions.SpaceLG))
            actionButton()
        }
    }
}
