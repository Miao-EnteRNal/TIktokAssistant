package com.example.dramaapp.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.dramaapp.ui.theme.*
import com.example.dramaapp.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoverScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var securityAnswer by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.PasswordRecovered -> {
                // Password recovered, navigate to login
                navController.popBackStack(Screen.Recover.route, inclusive = true)
            }
            is AuthState.Error -> {
                errorMessage = (authState as AuthState.Error).message
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = { Text("找回密码", color = AppleTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppleBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Logo
            Surface(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.size(80.dp),
                color = AppleBlue
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "找回密码",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppleTextPrimary
            )

            Text(
                text = "通过密保问题重置密码",
                fontSize = 14.sp,
                color = AppleTextSecondary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Step indicator
            val currentStep = when (authState) {
                is AuthState.SecurityQuestionLoaded -> 2
                else -> 1
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepIndicator(step = 1, currentStep = currentStep, label = "输入用户名")
                StepConnector(isActive = currentStep >= 2)
                StepIndicator(step = 2, currentStep = currentStep, label = "验证密保")
                StepConnector(isActive = currentStep >= 3)
                StepIndicator(step = 3, currentStep = currentStep, label = "设置密码")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Username input
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("用户名") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = authState !is AuthState.SecurityQuestionLoaded,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppleBlue,
                    unfocusedBorderColor = AppleDivider,
                    focusedLabelColor = AppleBlue,
                    cursorColor = AppleBlue,
                    disabledBorderColor = AppleDivider,
                    disabledTextColor = AppleTextSecondary
                )
            )

            // Show security question if loaded
            if (authState is AuthState.SecurityQuestionLoaded) {
                val state = authState as AuthState.SecurityQuestionLoaded
                Spacer(modifier = Modifier.height(16.dp))

                // Display security question
                OutlinedTextField(
                    value = state.question,
                    onValueChange = { },
                    label = { Text("安全问题") },
                    singleLine = true,
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppleBlue,
                        unfocusedBorderColor = AppleDivider,
                        focusedLabelColor = AppleBlue,
                        cursorColor = AppleBlue
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Security answer input
                OutlinedTextField(
                    value = securityAnswer,
                    onValueChange = { securityAnswer = it },
                    label = { Text("安全问题答案") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppleBlue,
                        unfocusedBorderColor = AppleDivider,
                        focusedLabelColor = AppleBlue,
                        cursorColor = AppleBlue
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // New password input
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("新密码") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                tint = AppleTextSecondary
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppleBlue,
                        unfocusedBorderColor = AppleDivider,
                        focusedLabelColor = AppleBlue,
                        cursorColor = AppleBlue
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Confirm password input
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("确认新密码") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                tint = AppleTextSecondary
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppleBlue,
                        unfocusedBorderColor = AppleDivider,
                        focusedLabelColor = AppleBlue,
                        cursorColor = AppleBlue
                    )
                )
            }

            // Error message
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage!!,
                    color = AppleRed,
                    fontSize = 14.sp
                )
            }

            // Success message
            if (authState is AuthState.PasswordRecovered) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = (authState as AuthState.PasswordRecovered).message,
                    color = AppleBlue,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action button
            Button(
                onClick = {
                    errorMessage = null
                    when {
                        username.isBlank() -> errorMessage = "请输入用户名"
                        authState is AuthState.SecurityQuestionLoaded -> {
                            when {
                                securityAnswer.isBlank() -> errorMessage = "请回答安全问题"
                                newPassword.isBlank() -> errorMessage = "请输入新密码"
                                newPassword.length < 6 -> errorMessage = "密码至少6位"
                                newPassword != confirmPassword -> errorMessage = "两次密码不一致"
                                else -> {
                                    val state = authState as AuthState.SecurityQuestionLoaded
                                    viewModel.recoverPassword(state.username, securityAnswer, newPassword)
                                }
                            }
                        }
                        else -> viewModel.loadSecurityQuestion(username)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppleBlue),
                enabled = authState !is AuthState.Loading
            ) {
                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = if (authState is AuthState.SecurityQuestionLoaded) "重置密码" else "获取安全问题",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Back to login link
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "想起密码了?",
                    fontSize = 14.sp,
                    color = AppleTextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(onClick = {
                    navController.popBackStack()
                }) {
                    Text(
                        text = "去登录",
                        fontSize = 14.sp,
                        color = AppleBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(
    step: Int,
    currentStep: Int,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (step <= currentStep) AppleBlue else AppleDivider,
            modifier = Modifier.size(32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = step.toString(),
                    color = if (step <= currentStep) Color.White else AppleTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (step <= currentStep) AppleTextPrimary else AppleTextSecondary
        )
    }
}

@Composable
private fun StepConnector(
    isActive: Boolean
) {
    Box(
        modifier = Modifier
            .width(24.dp)
            .height(2.dp)
            .background(if (isActive) AppleBlue else AppleDivider)
    )
}
