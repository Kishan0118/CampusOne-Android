package com.campusone.app.feature.auth.presentation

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.ui.components.CampusOnePrimaryButton
import com.campusone.app.ui.components.CampusOneSecondaryButton
import com.campusone.app.ui.theme.CampusOneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpVerificationScreen(
    email: String,
    collegeCode: String,
    onBackClick: () -> Unit,
    onVerified: () -> Unit,
    onPendingVerification: () -> Unit,
    viewModel: OtpVerificationViewModel = hiltViewModel()
) {
    val otp by viewModel.otp.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val countdown by viewModel.countdown.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is OtpVerificationViewModel.OtpVerificationEvent.Success -> onVerified()
                is OtpVerificationViewModel.OtpVerificationEvent.PendingVerification -> onPendingVerification()
                is OtpVerificationViewModel.OtpVerificationEvent.CodeResent -> {
                    snackbarHostState.showSnackbar("A new code has been sent.")
                }
                is OtpVerificationViewModel.OtpVerificationEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    val maskedEmail = remember(email) {
        val atIndex = email.indexOf('@')
        if (atIndex <= 2) {
            "***${email.substring(atIndex.coerceAtLeast(0))}"
        } else {
            val local = email.substring(0, atIndex)
            val maskedLocal = if (local.length <= 2) local else "${local.take(2)}***"
            "$maskedLocal@${email.substring(atIndex + 1)}"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verify OTP") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(CampusOneTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CampusOneTheme.spacing.large),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(CampusOneTheme.spacing.medium)
                    ) {
                        Text(
                            text = "Enter the six-digit code",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "We sent a verification code to $maskedEmail",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = otp,
                            onValueChange = viewModel::onOtpChange,
                            label = { Text("Verification code") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            supportingText = {
                                if (otp.length < 6 && otp.isNotEmpty()) {
                                    Text("${otp.length}/6 digits")
                                }
                            }
                        )

                        CampusOnePrimaryButton(
                            text = "Verify code",
                            onClick = { viewModel.verifyOtp(email, collegeCode) },
                            isLoading = isLoading,
                            enabled = otp.length == 6 && !isLoading
                        )
                    }
                }

                Spacer(modifier = Modifier.height(CampusOneTheme.spacing.medium))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onBackClick,
                        enabled = !isLoading
                    ) {
                        Text("Change email")
                    }

                    TextButton(
                        onClick = { viewModel.resendOtp(email, collegeCode) },
                        enabled = countdown == 0 && !isLoading
                    ) {
                        Text(
                            if (countdown > 0) "Resend in ${countdown}s" else "Resend code"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(CampusOneTheme.spacing.small))
                CampusOneSecondaryButton(
                    text = "Back to sign in",
                    onClick = onBackClick,
                    enabled = !isLoading
                )
            }
        }
    }
}
