package com.campusone.app.feature.auth.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusone.app.feature.auth.domain.CollegeOption
import com.campusone.app.ui.components.CampusOnePrimaryButton
import com.campusone.app.ui.theme.CampusOneTheme

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onForgotPassword: (email: String, collegeCode: String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val enrollmentNumber by viewModel.enrollmentNumber.collectAsState()
    val collegeCode by viewModel.collegeCode.collectAsState()
    val colleges by viewModel.colleges.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isCollegeLoading by viewModel.isCollegeLoading.collectAsState()
    val collegeError by viewModel.collegeError.collectAsState()
    val focusManager = LocalFocusManager.current

    var showCollegePicker by remember { mutableStateOf(false) }
    var collegeSearchQuery by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }
    var contentVisible by remember { mutableStateOf(false) }

    val selectedCollege = colleges.firstOrNull { it.code == collegeCode }
    val filteredColleges = remember(colleges, collegeSearchQuery) {
        if (collegeSearchQuery.isBlank()) colleges
        else colleges.filter {
            it.name.contains(collegeSearchQuery, ignoreCase = true) ||
                it.code.contains(collegeSearchQuery, ignoreCase = true)
        }
    }

    LaunchedEffect(Unit) {
        contentVisible = true
        viewModel.loginEvent.collect { event ->
            when (event) {
                LoginViewModel.LoginEvent.Success -> {
                    loginError = null
                    focusManager.clearFocus()
                    onLoginSuccess()
                }
                is LoginViewModel.LoginEvent.Error -> loginError = event.message
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CampusOneTheme.spacing.medium, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = contentVisible,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 10 })
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = "CampusOne",
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Text(
                        text = "Welcome to CampusOne",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Sign in with your college account",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Surface(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Your campus account",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(enabled = !isCollegeLoading) {
                                loginError = null
                                showCollegePicker = true
                            }
                    ) {
                        OutlinedTextField(
                            value = selectedCollege?.name.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text("College") },
                            placeholder = {
                                Text(if (isCollegeLoading) "Loading colleges..." else "Choose your college")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose college")
                            },
                            singleLine = true
                        )
                    }

                    if (collegeError != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = collegeError ?: "Could not load colleges.",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(onClick = viewModel::loadColleges) {
                                Text("Retry")
                            }
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            loginError = null
                            viewModel.onEmailChange(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("College email") },
                        placeholder = { Text("name@college.edu") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            loginError = null
                            viewModel.onPasswordChange(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true
                    )

                    TextButton(
                        onClick = { onForgotPassword(email.trim(), collegeCode.trim()) },
                        modifier = Modifier.align(Alignment.End),
                        enabled = !isLoading
                    ) {
                        Text("Forgot password?")
                    }

                    OutlinedTextField(
                        value = enrollmentNumber,
                        onValueChange = {
                            loginError = null
                            viewModel.onEnrollmentNumberChange(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Registration / enrollment number") },
                        placeholder = { Text("Enter your student number") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.login()
                            }
                        ),
                        supportingText = {
                            Text("Required for students. Staff and college admins can leave this blank.")
                        },
                        singleLine = true
                    )

                    if (loginError != null) {
                        Text(
                            text = loginError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    CampusOnePrimaryButton(
                        text = "Sign in",
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.login()
                        },
                        isLoading = isLoading,
                        enabled = !isLoading && !isCollegeLoading
                    )

                    Text(
                        text = "Your dashboard and access are assigned by your college.",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Secure access for your campus community",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showCollegePicker) {
        AlertDialog(
            onDismissRequest = {
                showCollegePicker = false
                collegeSearchQuery = ""
            },
            title = { Text("Choose your college") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                ) {
                    OutlinedTextField(
                        value = collegeSearchQuery,
                        onValueChange = { collegeSearchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search colleges") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    when {
                        isCollegeLoading -> Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                        collegeError != null -> Text(
                            text = collegeError ?: "Unable to load colleges.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                        filteredColleges.isEmpty() -> Text(
                            text = "No colleges match your search.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        else -> LazyColumn(modifier = Modifier.heightIn(max = 330.dp)) {
                            items(filteredColleges, key = CollegeOption::code) { college ->
                                TextButton(
                                    onClick = {
                                        viewModel.onCollegeCodeChange(college.code)
                                        showCollegePicker = false
                                        collegeSearchQuery = ""
                                        loginError = null
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = college.name,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = college.code,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showCollegePicker = false
                    collegeSearchQuery = ""
                }) {
                    Text("Close")
                }
            }
        )
    }
}
