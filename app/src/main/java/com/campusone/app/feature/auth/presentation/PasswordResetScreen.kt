package com.campusone.app.feature.auth.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.ui.components.CampusOnePrimaryButton
import com.campusone.app.ui.theme.CampusOneTheme

@Composable
fun PasswordResetScreen(
    email: String,
    collegeCode: String,
    onBackToLogin: () -> Unit,
    viewModel: PasswordResetViewModel = hiltViewModel()
) {
    val stage by viewModel.stage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var otp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(stage) {
        if (stage == PasswordResetViewModel.Stage.VERIFY_CODE) otp = ""
        if (stage == PasswordResetViewModel.Stage.CHOOSE_PASSWORD) {
            password = ""
            confirmation = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CampusOneTheme.spacing.medium, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(68.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (stage) {
                            PasswordResetViewModel.Stage.REQUEST_CODE -> Icons.Filled.LockReset
                            PasswordResetViewModel.Stage.VERIFY_CODE -> Icons.Filled.MarkEmailRead
                            PasswordResetViewModel.Stage.CHOOSE_PASSWORD -> Icons.Filled.Security
                            PasswordResetViewModel.Stage.COMPLETE -> Icons.Filled.CheckCircle
                        },
                        contentDescription = null,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = when (stage) {
                    PasswordResetViewModel.Stage.REQUEST_CODE -> "Reset your password"
                    PasswordResetViewModel.Stage.VERIFY_CODE -> "Check your email"
                    PasswordResetViewModel.Stage.CHOOSE_PASSWORD -> "Create a new password"
                    PasswordResetViewModel.Stage.COMPLETE -> "Password updated"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (stage) {
                    PasswordResetViewModel.Stage.REQUEST_CODE ->
                        "We’ll send a one-time code to the email registered with your college."
                    PasswordResetViewModel.Stage.VERIFY_CODE ->
                        "Enter the six-digit code sent to $email. It expires in 5 minutes."
                    PasswordResetViewModel.Stage.CHOOSE_PASSWORD ->
                        "Choose a strong password you haven’t used for CampusOne before."
                    PasswordResetViewModel.Stage.COMPLETE ->
                        "Your password is changed and your existing sessions have been signed out."
                },
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
                shadowElevation = 3.dp
            ) {
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 8 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 8 })
                    },
                    label = "password-reset-stage"
                ) { currentStage ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (currentStage) {
                            PasswordResetViewModel.Stage.REQUEST_CODE -> {
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("College email") },
                                    readOnly = true,
                                    singleLine = true
                                )
                                Text(
                                    text = "College: ${collegeCode.ifBlank { "Not selected" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                CampusOnePrimaryButton(
                                    text = "Send reset code",
                                    onClick = { viewModel.requestCode(email, collegeCode) },
                                    isLoading = isLoading,
                                    enabled = !isLoading
                                )
                            }

                            PasswordResetViewModel.Stage.VERIFY_CODE -> {
                                OutlinedTextField(
                                    value = otp,
                                    onValueChange = { value ->
                                        otp = value.filter(Char::isDigit).take(6)
                                        viewModel.clearError()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("6-digit verification code") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    supportingText = { Text("${otp.length}/6 digits") },
                                    singleLine = true
                                )
                                CampusOnePrimaryButton(
                                    text = "Verify code",
                                    onClick = { viewModel.verifyCode(email, collegeCode, otp) },
                                    isLoading = isLoading,
                                    enabled = !isLoading && otp.length == 6
                                )
                                TextButton(
                                    onClick = { viewModel.requestCode(email, collegeCode) },
                                    enabled = !isLoading
                                ) {
                                    Text("Resend code")
                                }
                            }

                            PasswordResetViewModel.Stage.CHOOSE_PASSWORD -> {
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        viewModel.clearError()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("New password") },
                                    visualTransformation = if (showPassword) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Filled.VisibilityOff
                                                else Icons.Filled.Visibility,
                                                contentDescription = if (showPassword) "Hide password"
                                                else "Show password"
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    supportingText = { Text("Use 10 to 128 characters.") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = confirmation,
                                    onValueChange = {
                                        confirmation = it
                                        viewModel.clearError()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Confirm new password") },
                                    visualTransformation = if (showConfirmation) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showConfirmation = !showConfirmation }) {
                                            Icon(
                                                imageVector = if (showConfirmation) Icons.Filled.VisibilityOff
                                                else Icons.Filled.Visibility,
                                                contentDescription = if (showConfirmation) "Hide password"
                                                else "Show password"
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true
                                )
                                CampusOnePrimaryButton(
                                    text = "Update password",
                                    onClick = {
                                        viewModel.completeReset(email, collegeCode, password, confirmation)
                                    },
                                    isLoading = isLoading,
                                    enabled = !isLoading
                                )
                            }

                            PasswordResetViewModel.Stage.COMPLETE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Your new password is ready.")
                                }
                                Button(
                                    onClick = onBackToLogin,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = MaterialTheme.shapes.large
                                ) {
                                    Text("Back to sign in")
                                }
                            }
                        }

                        if (error != null) {
                            Text(
                                text = error ?: "",
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            if (stage != PasswordResetViewModel.Stage.COMPLETE) {
                TextButton(onClick = onBackToLogin, enabled = !isLoading) {
                    Text("Back to sign in")
                }
            }
        }
    }
}
