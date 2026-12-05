package com.example.voiceup.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.voiceup.ui.theme.Dimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClosureConfirmationSheet(
    onConfirmClose: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.SpaceLG)
        ) {
            Text(
                text = "Close this issue?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

            Text(
                text = "Confirm that your issue has been completely solved.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

            VoiceUpPrimaryButton(
                text = "Yes, Close Issue",
                onClick = onConfirmClose
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

            VoiceUpSecondaryButton(
                text = "Cancel",
                onClick = onDismiss
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceMD))
        }
    }
}
