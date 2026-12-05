package com.example.voiceup.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import com.example.voiceup.ui.theme.VoiceUpTextBodyLight
import com.example.voiceup.ui.theme.VoiceUpTextHeadingLight

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Something went wrong"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.SpaceXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = StatusError,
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

        Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

        VoiceUpSecondaryButton(
            text = "Try Again",
            onClick = onRetry,
            fullWidth = false
        )
    }
}
