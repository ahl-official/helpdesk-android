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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.voiceup.ui.theme.Dimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RejectionSheet(
    onSubmitRejection: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var reasonText by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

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
                text = "What is still wrong?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

            Text(
                text = "Please tell the resolver what needs to be fixed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

            VoiceUpTextField(
                value = reasonText,
                onValueChange = {
                    reasonText = it
                    if (it.isNotBlank()) showError = false
                },
                label = "Reason",
                placeholder = "Describe what is still not solved...",
                isError = showError,
                errorMessage = if (showError) "Reason is required" else null,
                singleLine = false,
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

            VoiceUpDestructiveButton(
                text = "Submit Feedback",
                onClick = {
                    if (reasonText.isBlank()) {
                        showError = true
                    } else {
                        onSubmitRejection(reasonText)
                    }
                }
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
