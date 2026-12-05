package com.example.voiceup.ui.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.voiceup.data.repository.AhlAuthRepository
import com.example.voiceup.ui.components.VoiceUpPrimaryButton
import com.example.voiceup.ui.components.VoiceUpTextField
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    onSignInSuccess: () -> Unit
) {
    var phoneDigits by remember { mutableStateOf("") } // Strictly 10 digits
    var otpDigits by remember { mutableStateOf("") }   // Strictly 6 digits
    var activeSessionId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val authError by AhlAuthRepository.authError.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val isPhoneValid = phoneDigits.length == 10
    val isOtpValid = otpDigits.length == 6

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimensions.ScreenMargin),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "VoiceUp",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Every concern matters",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceXL))

            Card(
                shape = RoundedCornerShape(Dimensions.CardRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimensions.SpaceLG)
                ) {
                    Text(
                        text = if (activeSessionId == null) "Sign In with WhatsApp" else "Verify OTP",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

                    if (!authError.isNullOrEmpty()) {
                        Text(
                            text = authError!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusError,
                            modifier = Modifier.padding(bottom = Dimensions.SpaceMD)
                        )
                    }

                    if (activeSessionId == null) {
                        // Step 1: Enter 10-Digit Mobile Number with fixed +91 prefix
                        Text(
                            text = "Mobile Number",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = Dimensions.SpaceXXS)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Card(
                                shape = RoundedCornerShape(Dimensions.InputRadius),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .height(52.dp)
                                    .padding(end = Dimensions.SpaceXS)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .height(52.dp)
                                        .padding(horizontal = Dimensions.SpaceMD),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "+91",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            VoiceUpTextField(
                                value = phoneDigits,
                                onValueChange = { input ->
                                    val digitsOnly = input.filter { it.isDigit() }.take(10)
                                    phoneDigits = digitsOnly
                                },
                                label = "",
                                placeholder = "10-digit mobile number",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

                        VoiceUpPrimaryButton(
                            text = if (isLoading) "Sending OTP..." else "Send OTP",
                            enabled = !isLoading && isPhoneValid,
                            onClick = {
                                isLoading = true
                                coroutineScope.launch {
                                    val normalizedWaNumber = "91$phoneDigits"
                                    val sessId = AhlAuthRepository.requestOtp(normalizedWaNumber)
                                    isLoading = false
                                    if (sessId != null) {
                                        activeSessionId = sessId
                                        otpDigits = ""
                                    }
                                }
                            }
                        )
                    } else {
                        // Step 2: Enter 6-digit OTP
                        Text(
                            text = "OTP sent to +91 $phoneDigits",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = Dimensions.SpaceMD)
                        )

                        VoiceUpTextField(
                            value = otpDigits,
                            onValueChange = { input ->
                                val digitsOnly = input.filter { it.isDigit() }.take(6)
                                otpDigits = digitsOnly
                            },
                            label = "6-Digit OTP",
                            placeholder = "Enter 6-digit OTP",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

                        VoiceUpPrimaryButton(
                            text = if (isLoading) "Verifying..." else "Verify OTP",
                            enabled = !isLoading && isOtpValid,
                            onClick = {
                                isLoading = true
                                coroutineScope.launch {
                                    val success = AhlAuthRepository.verifyOtp(activeSessionId!!, otpDigits)
                                    isLoading = false
                                    if (success) {
                                        onSignInSuccess()
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

                        // Bottom Action Row: Resend OTP and Change Number
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    coroutineScope.launch {
                                        val normalizedWaNumber = "91$phoneDigits"
                                        val newSessId = AhlAuthRepository.requestOtp(normalizedWaNumber)
                                        if (newSessId != null) {
                                            activeSessionId = newSessId
                                            otpDigits = ""
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    text = "Resend OTP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            TextButton(
                                onClick = {
                                    activeSessionId = null
                                    otpDigits = ""
                                }
                            ) {
                                Text(
                                    text = "Change Number",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
