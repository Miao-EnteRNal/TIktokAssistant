package com.example.dramaapp.ui.screen.profile

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.dramaapp.ui.navigation.Screen
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val editMode by viewModel.editMode.collectAsState()
    val newUsername by viewModel.newUsername.collectAsState()
    val currentPassword by viewModel.currentPassword.collectAsState()
    val newPassword by viewModel.newPassword.collectAsState()
    val confirmPassword by viewModel.confirmPassword.collectAsState()
    val context = LocalContext.current

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.uploadAvatar(it) }
    }

    // Permission launcher for camera (optional)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            imagePickerLauncher.launch("image/*")
        }
    }

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = { Text("我的", color = AppleTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "返回", tint = AppleBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            ProfileUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            ProfileUiState.NotLoggedIn -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("请先登录", style = MaterialTheme.typography.bodyLarge, color = AppleTextSecondary)
                        Button(
                            onClick = { navController.navigate(Screen.Login.route) },
                            colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)
                        ) {
                            Text("去登录")
                        }
                    }
                }
            }
            is ProfileUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Profile header with avatar
                    ProfileHeader(
                        user = state.user,
                        isLoading = state.isLoading,
                        onAvatarClick = {
                            // Check permission and launch image picker
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                                == PackageManager.PERMISSION_GRANTED
                            ) {
                                imagePickerLauncher.launch("image/*")
                            } else {
                                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // User info section
                    UserInfoSection(
                        userId = state.user.id,
                        username = state.user.username,
                        editMode = editMode,
                        newUsername = newUsername,
                        currentPassword = currentPassword,
                        newPassword = newPassword,
                        confirmPassword = confirmPassword,
                        isLoading = state.isLoading,
                        onUsernameChange = { viewModel.setNewUsername(it) },
                        onCurrentPasswordChange = { viewModel.setCurrentPassword(it) },
                        onPasswordChange = { viewModel.setNewPassword(it) },
                        onConfirmPasswordChange = { viewModel.setConfirmPassword(it) },
                        onEditUsername = { viewModel.enterEditMode(EditMode.Username) },
                        onEditPassword = { viewModel.enterEditMode(EditMode.Password) },
                        onSaveUsername = { viewModel.saveUsername() },
                        onSavePassword = { viewModel.savePassword() },
                        onCancelEdit = { viewModel.enterEditMode(EditMode.None) }
                    )

                    // Error message
                    if (state.error != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = AppleRed.copy(alpha = 0.1f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Error, "Error", tint = AppleRed)
                                Text(state.error, color = AppleRed, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { viewModel.clearError() }) {
                                    Icon(Icons.Filled.Close, "Close", tint = AppleRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Settings section
                    SettingsSection(
                        onLogout = {
                            viewModel.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.VideoList.route) { inclusive = true }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    user: com.example.dramaapp.domain.model.User,
    isLoading: Boolean = false,
    onAvatarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppleCardBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar with edit button
            Box(
                modifier = Modifier.size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                // Loading indicator overlay
                if (isLoading) {
                    CircularProgressIndicator(
                        color = AppleBlue,
                        modifier = Modifier.size(100.dp)
                    )
                } else {
                    // Avatar image or placeholder
                    if (user.avatar != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(user.avatar)
                                .crossfade(true)
                                .build(),
                            contentDescription = "头像",
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(AppleDivider),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Default avatar placeholder with gradient
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AppleBlue, ApplePurple))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.username.firstOrNull()?.uppercase() ?: "?",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Edit avatar button overlay
                    IconButton(
                        onClick = onAvatarClick,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .background(AppleBlue, CircleShape)
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "编辑头像",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Username display
            Text(
                text = user.username,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppleTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "点击头像更换",
                fontSize = 12.sp,
                color = AppleTextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserInfoSection(
    userId: Long,
    username: String,
    editMode: EditMode,
    newUsername: String,
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    isLoading: Boolean = false,
    onUsernameChange: (String) -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onEditUsername: () -> Unit,
    onEditPassword: () -> Unit,
    onSaveUsername: () -> Unit,
    onSavePassword: () -> Unit,
    onCancelEdit: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppleCardBackground)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // User ID (non-editable)
            ListItem(
                headlineContent = { Text("用户ID", color = AppleTextPrimary) },
                supportingContent = { Text(userId.toString(), color = AppleTextSecondary) },
                leadingContent = {
                    Icon(Icons.Filled.Badge, "ID", tint = AppleBlue)
                }
            )

            Divider(color = AppleDivider)

            // Username section
            when (editMode) {
                EditMode.Username -> {
                    ListItem(
                        headlineContent = { Text("用户名", color = AppleTextPrimary) },
                        leadingContent = {
                            Icon(Icons.Filled.Person, "Username", tint = AppleBlue)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = onUsernameChange,
                        label = { Text("新用户名 (4-16位)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSaveUsername,
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = AppleBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("保存")
                            }
                        }
                        OutlinedButton(
                            onClick = onCancelEdit,
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("取消")
                        }
                    }
                }
                EditMode.Password -> {
                    ListItem(
                        headlineContent = { Text("修改密码", color = AppleTextPrimary) },
                        leadingContent = {
                            Icon(Icons.Filled.Lock, "Password", tint = AppleBlue)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Current password field
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = onCurrentPasswordChange,
                        label = { Text("当前密码") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    "显示密码",
                                    tint = AppleTextSecondary
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // New password field
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = onPasswordChange,
                        label = { Text("新密码 (至少6位)") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    "显示密码",
                                    tint = AppleTextSecondary
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Confirm password field
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = onConfirmPasswordChange,
                        label = { Text("确认新密码") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSavePassword,
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = AppleBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("保存")
                            }
                        }
                        OutlinedButton(
                            onClick = onCancelEdit,
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("取消")
                        }
                    }
                }
                EditMode.None -> {
                    ListItem(
                        headlineContent = { Text("用户名", color = AppleTextPrimary) },
                        supportingContent = { Text(username, color = AppleTextSecondary) },
                        leadingContent = {
                            Icon(Icons.Filled.Person, "Username", tint = AppleBlue)
                        },
                        trailingContent = {
                            IconButton(onClick = onEditUsername) {
                                Icon(Icons.Filled.Edit, "编辑", tint = AppleBlue)
                            }
                        }
                    )

                    Divider(color = AppleDivider)

                    ListItem(
                        headlineContent = { Text("修改密码", color = AppleTextPrimary) },
                        supportingContent = { Text("点击修改", color = AppleTextSecondary) },
                        leadingContent = {
                            Icon(Icons.Filled.Lock, "Password", tint = AppleBlue)
                        },
                        trailingContent = {
                            IconButton(onClick = onEditPassword) {
                                Icon(Icons.Filled.Edit, "编辑", tint = AppleBlue)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    onLogout: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppleCardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ListItem(
                headlineContent = { Text("设置", color = AppleTextPrimary) },
                leadingContent = {
                    Icon(Icons.Filled.Settings, "Settings", tint = AppleTextSecondary)
                }
            )

            Divider(color = AppleDivider)

            ListItem(
                headlineContent = { Text("关于", color = AppleTextPrimary) },
                supportingContent = { Text("剧说 v1.0", color = AppleTextSecondary) },
                leadingContent = {
                    Icon(Icons.Filled.Info, "About", tint = AppleTextSecondary)
                }
            )

            Divider(color = AppleDivider)

            // Logout button
            ListItem(
                headlineContent = {
                    Text("退出登录", color = AppleRed, fontWeight = FontWeight.Medium)
                },
                leadingContent = {
                    Icon(Icons.Filled.Logout, "Logout", tint = AppleRed)
                },
                modifier = Modifier.clickable { onLogout() }
            )
        }
    }
}