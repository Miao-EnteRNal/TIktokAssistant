# Android UI Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Redesign Android client UI with Apple-style minimal design, add full-screen player with barrage system, comment section, and user authentication.

**Architecture:** Jetpack Compose UI with Material Design 3, ExoPlayer for video playback, custom Canvas overlay for barrage, Retrofit for API calls, Hilt for DI, DataStore for local storage. Backend uses Spring Boot WebFlux with MySQL for user data and SSE for real-time barrage.

**Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, ExoPlayer, Retrofit, Hilt, DataStore, Spring Boot WebFlux, MySQL, BCrypt

---

## File Structure

### Android New Files

```
android/app/src/main/java/com/example/dramaapp/
├── ui/
│   ├── theme/
│   │   ├── Color.kt              ← Apple-style color scheme
│   │   └── Type.kt               ← Typography
│   ├── components/
│   │   ├── VideoCard.kt          ← Video card component
│   │   ├── DanmakuOverlay.kt     ← Barrage rendering
│   │   ├── DanmakuControl.kt     ← Barrage control panel
│   │   ├── CommentSheet.kt       ← Comment bottom sheet
│   │   ├── CommentItem.kt        ← Comment item component
│   │   └── AppleTopBar.kt        ← Apple-style top bar
│   └── screen/
│       ├── home/
│       │   ├── HomeScreen.kt     ← Redesigned home
│       │   └── HomeViewModel.kt
│       ├── player/
│       │   ├── FullPlayerScreen.kt  ← Full-screen player
│       │   └── FullPlayerViewModel.kt
│       └── auth/
│           ├── LoginScreen.kt
│           ├── RegisterScreen.kt
│           ├── RecoverScreen.kt
│           └── AuthViewModel.kt
├── data/
│   ├── remote/
│   │   ├── api/
│   │   │   ├── AuthApi.kt
│   │   │   ├── CommentApi.kt
│   │   │   └── DanmakuApi.kt
│   │   └── dto/
│   │       ├── UserDto.kt
│   │       ├── CommentDto.kt
│   │       ├── DanmakuDto.kt
│   │       └── AuthRequest.kt
│   ├── repository/
│   │   ├── AuthRepositoryImpl.kt
│   │   ├── CommentRepositoryImpl.kt
│   │   └── DanmakuRepositoryImpl.kt
│   └── local/
│       └── UserPreferences.kt    ← User session storage
├── domain/
│   ├── model/
│   │   ├── User.kt
│   │   ├── Comment.kt
│   │   └── Danmaku.kt
│   └── repository/
│       ├── AuthRepository.kt
│       ├── CommentRepository.kt
│       └── DanmakuRepository.kt
└── di/
    └── AuthModule.kt              ← Hilt module for auth
```

### Backend New Files

```
backend/src/main/java/com/drama/
├── controller/
│   ├── AuthController.java
│   ├── CommentController.java
│   └── DanmakuController.java
├── service/
│   ├── AuthService.java
│   ├── CommentService.java
│   └── DanmakuService.java
├── entity/
│   ├── User.java
│   ├── Comment.java
│   └── Danmaku.java
├── repository/
│   ├── UserRepository.java
│   ├── CommentRepository.java
│   └── DanmakuRepository.java
└── dto/
    ├── AuthRequest.java
    ├── AuthResponse.java
    ├── CommentDto.java
    └── DanmakuDto.java
```

---

## Task 1: UI Theme - Apple Style Color Scheme

**Files:**
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/theme/Theme.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/theme/Color.kt`

- [ ] **Step 1: Create Color.kt with Apple-style colors**

```kotlin
package com.example.dramaapp.ui.theme

import androidx.compose.ui.graphics.Color

// Primary colors
val AppleBlue = Color(0xFF007AFF)
val AppleBlueDark = Color(0xFF5856D6)

// Background colors
val AppleBackground = Color(0xFFF5F5F7)
val AppleCardBackground = Color(0xFFFFFFFF)

// Text colors
val AppleTextPrimary = Color(0xFF1D1D1F)
val AppleTextSecondary = Color(0xFF86868B)

// Divider
val AppleDivider = Color(0xFFE5E5E5)

// Accent colors
val AppleRed = Color(0xFFFF3B30)
val AppleYellow = Color(0xFFFFEB3B)
val AppleCyan = Color(0xFF4FC3F7)
```

- [ ] **Step 2: Update Theme.kt with new color scheme**

```kotlin
package com.example.dramaapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppleLightColorScheme = lightColorScheme(
    primary = AppleBlue,
    secondary = AppleBlueDark,
    tertiary = AppleBlue,
    background = AppleBackground,
    surface = AppleCardBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = AppleTextPrimary,
    onSurface = AppleTextPrimary,
    error = AppleRed,
    onError = Color.White
)

@Composable
fun DramaAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppleLightColorScheme,
        typography = AppTypography,
        content = content
    )
}
```

- [ ] **Step 3: Create Type.kt with typography**

```kotlin
package com.example.dramaapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp
    )
)
```

- [ ] **Step 4: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/theme/
git commit -m "feat(ui): Add Apple-style color scheme and typography

- Add Color.kt with Apple design colors (#007aff primary)
- Update Theme.kt with new light color scheme
- Add Type.kt with typography definitions

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 2: Home Screen - Video Card Component

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/components/VideoCard.kt`

- [ ] **Step 1: Create VideoCard.kt component**

```kotlin
package com.example.dramaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.ui.theme.*

@Composable
fun VideoCard(
    video: Video,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Video thumbnail with play button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
                        )
                    )
            ) {
                // Play button
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Duration badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "3:24",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            // Video info
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppleTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Stats row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Likes
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Likes",
                            tint = AppleRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "2.3万",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleTextSecondary
                        )
                    }
                    
                    // Comments
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = AppleTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "1,280",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleTextSecondary
                        )
                    }
                    
                    // Shares
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Shares",
                            tint = AppleTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "3.2万",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleTextSecondary
                        )
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 2: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/components/VideoCard.kt
git commit -m "feat(ui): Add VideoCard component with Apple-style design

- Gradient thumbnail background
- Circular play button with backdrop blur effect
- Duration badge overlay
- Stats row with icons (likes, comments, shares)

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 3: Home Screen - Redesign

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeScreen.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeViewModel.kt`
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt`

- [ ] **Step 1: Create HomeViewModel.kt**

```kotlin
package com.example.dramaapp.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.usecase.GetVideoListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getVideoListUseCase: GetVideoListUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    sealed class UiState {
        object Loading : UiState()
        data class Success(val videos: List<Video>) : UiState()
        data class Error(val message: String) : UiState()
    }
    
    init {
        loadVideos()
    }
    
    fun loadVideos() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            getVideoListUseCase()
                .onSuccess { videos ->
                    _uiState.value = UiState.Success(videos)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "Unknown error")
                }
        }
    }
    
    fun retry() {
        loadVideos()
    }
}
```

- [ ] **Step 2: Create HomeScreen.kt with Apple-style design**

```kotlin
package com.example.dramaapp.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.dramaapp.ui.components.VideoCard
import com.example.dramaapp.ui.navigation.navigateToVideoPlayer
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Logo
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AppleBlue,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Logo",
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Text(
                            text = "剧说",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppleTextPrimary
                        )
                    }
                },
                actions = {
                    // Search button
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = AppleTextSecondary
                        )
                    }
                    // Profile button
                    IconButton(onClick = { /* TODO: Navigate to login */ }) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profile",
                            tint = AppleTextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppleCardBackground
                )
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is HomeViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is HomeViewModel.UiState.Success -> {
                val videos = state.videos
                if (videos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无视频",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppleTextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(videos, key = { it.id }) { video ->
                            VideoCard(
                                video = video,
                                onClick = { navigateToVideoPlayer(navController, video.id) }
                            )
                        }
                    }
                }
            }
            is HomeViewModel.UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppleRed
                        )
                        Button(
                            onClick = { viewModel.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppleBlue
                            )
                        ) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 3: Update NavGraph.kt to use HomeScreen**

Add the HomeScreen route and update the navigation graph. Modify the `NavGraph.kt` file to include:

```kotlin
// Add import
import com.example.dramaapp.ui.screen.home.HomeScreen

// In the NavGraph composable, replace the video list route:
composable(route = Screen.VideoList.route) {
    HomeScreen(navController = navController)
}
```

- [ ] **Step 4: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/home/
git add android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt
git commit -m "feat(ui): Redesign HomeScreen with Apple-style

- Add HomeViewModel for state management
- Create HomeScreen with gradient top bar
- Use VideoCard components in LazyColumn
- Apple background color (#f5f5f7)
- Logo + title + search/profile icons

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 4: Backend - User Entity and Repository

**Files:**
- Create: `backend/src/main/java/com/drama/entity/User.java`
- Create: `backend/src/main/java/com/drama/repository/UserRepository.java`

- [ ] **Step 1: Create User.java entity**

```java
package com.drama.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 16)
    private String username;
    
    @Column(nullable = false)
    private String passwordHash;
    
    @Column(nullable = false)
    private String securityQuestion;
    
    @Column(nullable = false)
    private String securityAnswerHash;
    
    @Column(length = 255)
    private String avatar;
    
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public User() {}
    
    public User(String username, String passwordHash, String securityAnswerHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.securityQuestion = "您的出生城市是？";
        this.securityAnswerHash = securityAnswerHash;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getSecurityQuestion() { return securityQuestion; }
    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }
    
    public String getSecurityAnswerHash() { return securityAnswerHash; }
    public void setSecurityAnswerHash(String securityAnswerHash) { this.securityAnswerHash = securityAnswerHash; }
    
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

- [ ] **Step 2: Create UserRepository.java**

```java
package com.drama.repository;

import com.drama.entity.User;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends R2dbcRepository<User, Long> {
    
    Mono<User> findByUsername(String username);
    
    Mono<Boolean> existsByUsername(String username);
}
```

- [ ] **Step 3: Run backend tests**

Run: `cd backend && ./mvnw test -Dtest=UserRepositoryTest`
Expected: Tests pass (or no test yet)

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/drama/entity/User.java
git add backend/src/main/java/com/drama/repository/UserRepository.java
git commit -m "feat(backend): Add User entity and repository

- User entity with username, passwordHash, security fields
- Fixed security question: '您的出生城市是？'
- UserRepository with findByUsername and existsByUsername

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 5: Backend - Auth Service and Controller

**Files:**
- Create: `backend/src/main/java/com/drama/service/AuthService.java`
- Create: `backend/src/main/java/com/drama/controller/AuthController.java`
- Create: `backend/src/main/java/com/drama/dto/AuthRequest.java`
- Create: `backend/src/main/java/com/drama/dto/AuthResponse.java`

- [ ] **Step 1: Add BCrypt dependency to pom.xml**

Add to `backend/pom.xml` dependencies section:

```xml
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-crypto</artifactId>
</dependency>
```

- [ ] **Step 2: Create AuthRequest.java**

```java
package com.drama.dto;

public record AuthRequest(
    String username,
    String password,
    String securityAnswer
) {}
```

- [ ] **Step 3: Create AuthResponse.java**

```java
package com.drama.dto;

public record AuthResponse(
    boolean success,
    String message,
    Long userId,
    String username,
    String securityQuestion
) {
    public static AuthResponse success(Long userId, String username) {
        return new AuthResponse(true, "Success", userId, username, null);
    }
    
    public static AuthResponse failure(String message) {
        return new AuthResponse(false, message, null, null, null);
    }
    
    public static AuthResponse withQuestion(String username, String question) {
        return new AuthResponse(true, null, null, username, question);
    }
}
```

- [ ] **Step 4: Create AuthService.java**

```java
package com.drama.service;

import com.drama.dto.AuthRequest;
import com.drama.dto.AuthResponse;
import com.drama.entity.User;
import com.drama.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    
    public Mono<AuthResponse> register(AuthRequest request) {
        return userRepository.existsByUsername(request.username())
            .flatMap(exists -> {
                if (exists) {
                    return Mono.just(AuthResponse.failure("用户名已存在"));
                }
                
                String passwordHash = passwordEncoder.encode(request.password());
                String answerHash = passwordEncoder.encode(request.securityAnswer());
                
                User user = new User(request.username(), passwordHash, answerHash);
                return userRepository.save(user)
                    .map(saved -> AuthResponse.success(saved.getId(), saved.getUsername()));
            });
    }
    
    public Mono<AuthResponse> login(AuthRequest request) {
        return userRepository.findByUsername(request.username())
            .map(user -> {
                if (passwordEncoder.matches(request.password(), user.getPasswordHash())) {
                    return AuthResponse.success(user.getId(), user.getUsername());
                }
                return AuthResponse.failure("密码错误");
            })
            .defaultIfEmpty(AuthResponse.failure("用户不存在"));
    }
    
    public Mono<AuthResponse> getSecurityQuestion(String username) {
        return userRepository.findByUsername(username)
            .map(user -> AuthResponse.withQuestion(user.getUsername(), user.getSecurityQuestion()))
            .defaultIfEmpty(AuthResponse.failure("用户不存在"));
    }
    
    public Mono<AuthResponse> recoverPassword(AuthRequest request) {
        return userRepository.findByUsername(request.username())
            .flatMap(user -> {
                if (!passwordEncoder.matches(request.securityAnswer(), user.getSecurityAnswerHash())) {
                    return Mono.just(AuthResponse.failure("密保答案错误"));
                }
                
                String newPasswordHash = passwordEncoder.encode(request.password());
                user.setPasswordHash(newPasswordHash);
                return userRepository.save(user)
                    .map(saved -> AuthResponse.success(saved.getId(), saved.getUsername()));
            })
            .defaultIfEmpty(AuthResponse.failure("用户不存在"));
    }
}
```

- [ ] **Step 5: Create AuthController.java**

```java
package com.drama.controller;

import com.drama.dto.AuthRequest;
import com.drama.dto.AuthResponse;
import com.drama.service.AuthService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/register")
    public Mono<AuthResponse> register(@RequestBody AuthRequest request) {
        return authService.register(request);
    }
    
    @PostMapping("/login")
    public Mono<AuthResponse> login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }
    
    @GetMapping("/question/{username}")
    public Mono<AuthResponse> getSecurityQuestion(@PathVariable String username) {
        return authService.getSecurityQuestion(username);
    }
    
    @PostMapping("/recover")
    public Mono<AuthResponse> recoverPassword(@RequestBody AuthRequest request) {
        return authService.recoverPassword(request);
    }
}
```

- [ ] **Step 6: Run backend build**

Run: `cd backend && ./mvnw clean compile`
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add backend/pom.xml
git add backend/src/main/java/com/drama/service/AuthService.java
git add backend/src/main/java/com/drama/controller/AuthController.java
git add backend/src/main/java/com/drama/dto/AuthRequest.java
git add backend/src/main/java/com/drama/dto/AuthResponse.java
git commit -m "feat(backend): Add authentication API

- AuthController with register, login, recover endpoints
- AuthService with BCrypt password encoding
- Fixed security question for password recovery
- AuthRequest/AuthResponse DTOs

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 6: Android - Auth Data Layer

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/api/AuthApi.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/dto/AuthRequest.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/dto/AuthResponse.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/dto/UserDto.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/local/UserPreferences.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/model/User.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/repository/AuthRepository.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/repository/AuthRepositoryImpl.kt`

- [ ] **Step 1: Create AuthRequest.kt**

```kotlin
package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthRequest(
    val username: String,
    val password: String,
    val securityAnswer: String? = null
)
```

- [ ] **Step 2: Create AuthResponse.kt**

```kotlin
package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val userId: Long? = null,
    val username: String? = null,
    val securityQuestion: String? = null
)
```

- [ ] **Step 3: Create UserDto.kt**

```kotlin
package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Long,
    val username: String,
    val avatar: String? = null
)
```

- [ ] **Step 4: Create User.kt domain model**

```kotlin
package com.example.dramaapp.domain.model

data class User(
    val id: Long,
    val username: String,
    val avatar: String? = null
)
```

- [ ] **Step 5: Create AuthApi.kt**

```kotlin
package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.AuthRequest
import com.example.dramaapp.data.remote.dto.AuthResponse
import retrofit2.http.*

interface AuthApi {
    
    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse
    
    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse
    
    @GET("api/auth/question/{username}")
    suspend fun getSecurityQuestion(@Path("username") username: String): AuthResponse
    
    @POST("api/auth/recover")
    suspend fun recoverPassword(@Body request: AuthRequest): AuthResponse
}
```

- [ ] **Step 6: Create UserPreferences.kt**

```kotlin
package com.example.dramaapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val USER_ID_KEY = longPreferencesKey("user_id")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val TOKEN_KEY = stringPreferencesKey("token")
    }
    
    val userId: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }
    
    val username: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USERNAME_KEY]
    }
    
    suspend fun saveUser(userId: Long, username: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
            preferences[USERNAME_KEY] = username
        }
    }
    
    suspend fun clearUser() {
        context.dataStore.edit { preferences ->
            preferences.remove(USER_ID_KEY)
            preferences.remove(USERNAME_KEY)
            preferences.remove(TOKEN_KEY)
        }
    }
}
```

- [ ] **Step 7: Create AuthRepository.kt**

```kotlin
package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.User

interface AuthRepository {
    suspend fun register(username: String, password: String, securityAnswer: String): Result<User>
    suspend fun login(username: String, password: String): Result<User>
    suspend fun getSecurityQuestion(username: String): Result<String>
    suspend fun recoverPassword(username: String, securityAnswer: String, newPassword: String): Result<User>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
```

- [ ] **Step 8: Create AuthRepositoryImpl.kt**

```kotlin
package com.example.dramaapp.data.repository

import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.data.remote.api.AuthApi
import com.example.dramaapp.data.remote.dto.AuthRequest
import com.example.dramaapp.domain.model.User
import com.example.dramaapp.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences
) : AuthRepository {
    
    private var currentUser: User? = null
    
    override suspend fun register(username: String, password: String, securityAnswer: String): Result<User> {
        return try {
            val response = authApi.register(
                AuthRequest(username, password, securityAnswer)
            )
            if (response.success && response.userId != null && response.username != null) {
                val user = User(response.userId, response.username)
                currentUser = user
                userPreferences.saveUser(user.id, user.username)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "注册失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun login(username: String, password: String): Result<User> {
        return try {
            val response = authApi.login(AuthRequest(username, password))
            if (response.success && response.userId != null && response.username != null) {
                val user = User(response.userId, response.username)
                currentUser = user
                userPreferences.saveUser(user.id, user.username)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getSecurityQuestion(username: String): Result<String> {
        return try {
            val response = authApi.getSecurityQuestion(username)
            if (response.success && response.securityQuestion != null) {
                Result.success(response.securityQuestion)
            } else {
                Result.failure(Exception(response.message ?: "用户不存在"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun recoverPassword(username: String, securityAnswer: String, newPassword: String): Result<User> {
        return try {
            val response = authApi.recoverPassword(
                AuthRequest(username, newPassword, securityAnswer)
            )
            if (response.success && response.userId != null && response.username != null) {
                val user = User(response.userId, response.username)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "找回密码失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun logout() {
        currentUser = null
        userPreferences.clearUser()
    }
    
    override fun isLoggedIn(): Boolean = currentUser != null
}
```

- [ ] **Step 9: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 10: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/data/remote/api/AuthApi.kt
git add android/app/src/main/java/com/example/dramaapp/data/remote/dto/AuthRequest.kt
git add android/app/src/main/java/com/example/dramaapp/data/remote/dto/AuthResponse.kt
git add android/app/src/main/java/com/example/dramaapp/data/remote/dto/UserDto.kt
git add android/app/src/main/java/com/example/dramaapp/data/local/UserPreferences.kt
git add android/app/src/main/java/com/example/dramaapp/domain/model/User.kt
git add android/app/src/main/java/com/example/dramaapp/domain/repository/AuthRepository.kt
git add android/app/src/main/java/com/example/dramaapp/data/repository/AuthRepositoryImpl.kt
git commit -m "feat(android): Add authentication data layer

- AuthApi for login/register/recover endpoints
- AuthRequest/AuthResponse DTOs
- UserPreferences using DataStore
- AuthRepository interface and implementation

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 7: Android - Login Screen

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/auth/AuthViewModel.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/auth/LoginScreen.kt`
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt`

- [ ] **Step 1: Create AuthViewModel.kt**

```kotlin
package com.example.dramaapp.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.User
import com.example.dramaapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<AuthState>(AuthState.Idle)
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val user: User) : AuthState()
        data class Error(val message: String) : AuthState()
        data class SecurityQuestionLoaded(val username: String, val question: String) : AuthState()
    }
    
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            authRepository.login(username, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _uiState.value = AuthState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthState.Error(error.message ?: "登录失败")
                }
        }
    }
    
    fun register(username: String, password: String, securityAnswer: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            authRepository.register(username, password, securityAnswer)
                .onSuccess { user ->
                    _currentUser.value = user
                    _uiState.value = AuthState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthState.Error(error.message ?: "注册失败")
                }
        }
    }
    
    fun loadSecurityQuestion(username: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            authRepository.getSecurityQuestion(username)
                .onSuccess { question ->
                    _uiState.value = AuthState.SecurityQuestionLoaded(username, question)
                }
                .onFailure { error ->
                    _uiState.value = AuthState.Error(error.message ?: "用户不存在")
                }
        }
    }
    
    fun recoverPassword(username: String, securityAnswer: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            authRepository.recoverPassword(username, securityAnswer, newPassword)
                .onSuccess { user ->
                    _uiState.value = AuthState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthState.Error(error.message ?: "找回密码失败")
                }
        }
    }
    
    fun resetState() {
        _uiState.value = AuthState.Idle
    }
}
```

- [ ] **Step 2: Create LoginScreen.kt**

```kotlin
package com.example.dramaapp.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToRecover: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberPassword by remember { mutableStateOf(true) }
    
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(uiState) {
        if (uiState is AuthViewModel.AuthState.Success) {
            onLoginSuccess()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppleBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            
            // Logo
            Surface(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.size(72.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(AppleBlue, AppleBlueDark)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "剧说",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AppleTextPrimary
            )
            
            Text(
                text = "精彩短剧，一键追更",
                fontSize = 14.sp,
                color = AppleTextSecondary
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Login Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Username
                    Text(
                        text = "用户名",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = { Text("请输入用户名", color = AppleTextSecondary) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = AppleTextSecondary
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider,
                            focusedContainerColor = AppleBackground,
                            unfocusedContainerColor = AppleBackground
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Password
                    Text(
                        text = "密码",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("请输入密码", color = AppleTextSecondary) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = null,
                                tint = AppleTextSecondary
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                    tint = AppleTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider,
                            focusedContainerColor = AppleBackground,
                            unfocusedContainerColor = AppleBackground
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Remember password & Forgot password
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = rememberPassword,
                                onCheckedChange = { rememberPassword = it },
                                colors = CheckboxDefaults.colors(checkedColor = AppleBlue)
                            )
                            Text(
                                text = "记住密码",
                                fontSize = 13.sp,
                                color = AppleTextSecondary
                            )
                        }
                        TextButton(onClick = onNavigateToRecover) {
                            Text(
                                text = "忘记密码？",
                                fontSize = 13.sp,
                                color = AppleBlue
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Login button
                    Button(
                        onClick = {
                            if (username.isNotBlank() && password.isNotBlank()) {
                                viewModel.login(username, password)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)
                    ) {
                        if (uiState is AuthViewModel.AuthState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White
                            )
                        } else {
                            Text("登 录", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    
                    // Error message
                    if (uiState is AuthViewModel.AuthState.Error) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = (uiState as AuthViewModel.AuthState.Error).message,
                            color = AppleRed,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = AppleDivider
                        )
                        Text(
                            text = "  还没有账号？  ",
                            fontSize = 12.sp,
                            color = AppleTextSecondary
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = AppleDivider
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Register link
                    TextButton(
                        onClick = onNavigateToRegister,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "立即注册",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppleBlue
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Agreement
            Text(
                text = "登录即表示同意\n《用户协议》和《隐私政策》",
                fontSize = 12.sp,
                color = AppleTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
```

- [ ] **Step 3: Update NavGraph.kt to add auth routes**

Add the auth routes to the navigation graph. In `NavGraph.kt`:

```kotlin
// Add to the sealed class Screen:
object Login : Screen(route = "login")
object Register : Screen(route = "register")
object Recover : Screen(route = "recover")

// Add composable routes in NavGraph:
composable(route = Screen.Login.route) {
    LoginScreen(
        onNavigateToRegister = { navController.navigate(Screen.Register.route) },
        onNavigateToRecover = { navController.navigate(Screen.Recover.route) },
        onLoginSuccess = {
            navController.popBackStack()
            navController.navigate(Screen.VideoList.route)
        }
    )
}

// Add navigation helper functions:
fun navigateToLogin(navController: NavController) {
    navController.navigate(Screen.Login.route)
}
```

- [ ] **Step 4: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/auth/AuthViewModel.kt
git add android/app/src/main/java/com/example/dramaapp/ui/screen/auth/LoginScreen.kt
git add android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt
git commit -m "feat(android): Add LoginScreen with Apple-style design

- AuthViewModel for state management
- LoginScreen with gradient logo, rounded inputs
- Remember password checkbox
- Forgot password and register links
- Agreement text at bottom

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 8: Android - Register Screen

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/auth/RegisterScreen.kt`

- [ ] **Step 1: Create RegisterScreen.kt**

```kotlin
package com.example.dramaapp.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var securityAnswer by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    val uiState by viewModel.uiState.collectAsState()
    
    // Fixed security question
    val securityQuestion = "您的出生城市是？"
    
    LaunchedEffect(uiState) {
        if (uiState is AuthViewModel.AuthState.Success) {
            onRegisterSuccess()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppleBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "创建账号",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AppleTextPrimary
            )
            
            Text(
                text = "加入剧说，开启追剧之旅",
                fontSize = 14.sp,
                color = AppleTextSecondary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Register Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Username
                    Text(
                        text = "用户名",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = { Text("设置用户名（4-16位字母数字）", color = AppleTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, null, tint = AppleTextSecondary)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider,
                            focusedContainerColor = AppleBackground,
                            unfocusedContainerColor = AppleBackground
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Password
                    Text(
                        text = "密码",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("设置密码（6-20位）", color = AppleTextSecondary) },
                        leadingIcon = { Icon(Icons.Filled.Lock, null, tint = AppleTextSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    null,
                                    tint = AppleTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider,
                            focusedContainerColor = AppleBackground,
                            unfocusedContainerColor = AppleBackground
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Confirm Password
                    Text(
                        text = "确认密码",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = { Text("再次输入密码", color = AppleTextSecondary) },
                        leadingIcon = { Icon(Icons.Filled.Lock, null, tint = AppleTextSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    null,
                                    tint = AppleTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider,
                            focusedContainerColor = AppleBackground,
                            unfocusedContainerColor = AppleBackground
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Security Question (display only)
                    Text(
                        text = "密保问题",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = AppleBackground
                    ) {
                        Text(
                            text = securityQuestion,
                            modifier = Modifier.padding(12.dp),
                            color = AppleTextPrimary,
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        text = "用于找回密码",
                        fontSize = 11.sp,
                        color = AppleTextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Security Answer
                    Text(
                        text = "密保答案",
                        fontSize = 13.sp,
                        color = AppleTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = securityAnswer,
                        onValueChange = { securityAnswer = it },
                        placeholder = { Text("请输入密保答案", color = AppleTextSecondary) },
                        leadingIcon = { Icon(Icons.Filled.Edit, null, tint = AppleTextSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppleBlue,
                            unfocusedBorderColor = AppleDivider,
                            focusedContainerColor = AppleBackground,
                            unfocusedContainerColor = AppleBackground
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Register button
                    Button(
                        onClick = {
                            if (username.length in 4..16 &&
                                password.length in 6..20 &&
                                password == confirmPassword &&
                                securityAnswer.isNotBlank()
                            ) {
                                viewModel.register(username, password, securityAnswer)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)
                    ) {
                        if (uiState is AuthViewModel.AuthState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White
                            )
                        } else {
                            Text("注 册", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    
                    // Error message
                    if (uiState is AuthViewModel.AuthState.Error) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = (uiState as AuthViewModel.AuthState.Error).message,
                            color = AppleRed,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Login link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "已有账号？",
                            fontSize = 14.sp,
                            color = AppleTextSecondary
                        )
                        TextButton(onClick = onNavigateToLogin) {
                            Text(
                                text = "去登录",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppleBlue
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
```

- [ ] **Step 2: Add Register route to NavGraph**

In `NavGraph.kt`, add:

```kotlin
composable(route = Screen.Register.route) {
    RegisterScreen(
        onNavigateToLogin = { navController.popBackStack() },
        onRegisterSuccess = {
            navController.popBackStack()
            navController.navigate(Screen.VideoList.route)
        }
    )
}
```

- [ ] **Step 3: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/auth/RegisterScreen.kt
git add android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt
git commit -m "feat(android): Add RegisterScreen with security question

- Username, password, confirm password fields
- Fixed security question displayed
- Security answer input
- Form validation
- Navigation to login

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 9: Backend - Comment Entity and API

**Files:**
- Create: `backend/src/main/java/com/drama/entity/Comment.java`
- Create: `backend/src/main/java/com/drama/repository/CommentRepository.java`
- Create: `backend/src/main/java/com/drama/dto/CommentDto.java`
- Create: `backend/src/main/java/com/drama/service/CommentService.java`
- Create: `backend/src/main/java/com/drama/controller/CommentController.java`

- [ ] **Step 1: Create Comment.java entity**

```java
package com.drama.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long videoId;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false, length = 1000)
    private String content;
    
    private Long parentId; // null for top-level comments
    
    private Long replyToUserId; // user being replied to
    
    private Integer likes = 0;
    
    private Boolean isPinned = false;
    
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getVideoId() { return videoId; }
    public void setVideoId(Long videoId) { this.videoId = videoId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    
    public Long getReplyToUserId() { return replyToUserId; }
    public void setReplyToUserId(Long replyToUserId) { this.replyToUserId = replyToUserId; }
    
    public Integer getLikes() { return likes; }
    public void setLikes(Integer likes) { this.likes = likes; }
    
    public Boolean getIsPinned() { return isPinned; }
    public void setIsPinned(Boolean isPinned) { this.isPinned = isPinned; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

- [ ] **Step 2: Create CommentRepository.java**

```java
package com.drama.repository;

import com.drama.entity.Comment;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

public interface CommentRepository extends R2dbcRepository<Comment, Long> {
    
    Flux<Comment> findByVideoIdOrderByIsPinnedDescLikesDescCreatedAtDesc(Long videoId);
    
    Flux<Comment> findByVideoIdOrderByCreatedAtDesc(Long videoId);
    
    Flux<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);
}
```

- [ ] **Step 3: Create CommentDto.java**

```java
package com.drama.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CommentDto(
    Long id,
    Long videoId,
    Long userId,
    String userName,
    String userAvatar,
    String content,
    Long parentId,
    Long replyToUserId,
    String replyToUserName,
    Integer likes,
    Boolean isPinned,
    LocalDateTime createdAt,
    List<CommentDto> replies
) {}
```

- [ ] **Step 4: Create CommentService.java**

```java
package com.drama.service;

import com.drama.dto.CommentDto;
import com.drama.entity.Comment;
import com.drama.repository.CommentRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    
    public CommentService(CommentRepository commentRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }
    
    public Flux<CommentDto> getCommentsByVideoId(Long videoId, String sortBy) {
        Flux<Comment> comments = "newest".equals(sortBy)
            ? commentRepository.findByVideoIdOrderByCreatedAtDesc(videoId)
            : commentRepository.findByVideoIdOrderByIsPinnedDescLikesDescCreatedAtDesc(videoId);
        
        return comments.flatMap(this::toDto);
    }
    
    public Mono<CommentDto> createComment(Long videoId, Long userId, String content, Long parentId, Long replyToUserId) {
        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setReplyToUserId(replyToUserId);
        comment.setLikes(0);
        comment.setIsPinned(false);
        
        return commentRepository.save(comment)
            .flatMap(this::toDto);
    }
    
    public Mono<Void> likeComment(Long commentId) {
        return commentRepository.findById(commentId)
            .flatMap(comment -> {
                comment.setLikes(comment.getLikes() + 1);
                return commentRepository.save(comment);
            })
            .then();
    }
    
    public Mono<Void> pinComment(Long commentId) {
        return commentRepository.findById(commentId)
            .flatMap(comment -> {
                comment.setIsPinned(true);
                return commentRepository.save(comment);
            })
            .then();
    }
    
    private Mono<CommentDto> toDto(Comment comment) {
        return userRepository.findById(comment.getUserId())
            .map(user -> new CommentDto(
                comment.getId(),
                comment.getVideoId(),
                comment.getUserId(),
                user.getUsername(),
                user.getAvatar(),
                comment.getContent(),
                comment.getParentId(),
                comment.getReplyToUserId(),
                null,
                comment.getLikes(),
                comment.getIsPinned(),
                comment.getCreatedAt(),
                null
            ))
            .defaultIfEmpty(new CommentDto(
                comment.getId(),
                comment.getVideoId(),
                comment.getUserId(),
                "用户" + comment.getUserId(),
                null,
                comment.getContent(),
                comment.getParentId(),
                comment.getReplyToUserId(),
                null,
                comment.getLikes(),
                comment.getIsPinned(),
                comment.getCreatedAt(),
                null
            ));
    }
}
```

- [ ] **Step 5: Create CommentController.java**

```java
package com.drama.controller;

import com.drama.dto.CommentDto;
import com.drama.service.CommentService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    
    private final CommentService commentService;
    
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }
    
    @GetMapping("/{videoId}")
    public Flux<CommentDto> getComments(
        @PathVariable Long videoId,
        @RequestParam(defaultValue = "hot") String sortBy
    ) {
        return commentService.getCommentsByVideoId(videoId, sortBy);
    }
    
    @PostMapping
    public Mono<CommentDto> createComment(
        @RequestParam Long videoId,
        @RequestParam Long userId,
        @RequestParam String content,
        @RequestParam(required = false) Long parentId,
        @RequestParam(required = false) Long replyToUserId
    ) {
        return commentService.createComment(videoId, userId, content, parentId, replyToUserId);
    }
    
    @PostMapping("/{id}/like")
    public Mono<Void> likeComment(@PathVariable Long id) {
        return commentService.likeComment(id);
    }
    
    @PostMapping("/{id}/pin")
    public Mono<Void> pinComment(@PathVariable Long id) {
        return commentService.pinComment(id);
    }
}
```

- [ ] **Step 6: Build and verify**

Run: `cd backend && ./mvnw clean compile`
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/java/com/drama/entity/Comment.java
git add backend/src/main/java/com/drama/repository/CommentRepository.java
git add backend/src/main/java/com/drama/dto/CommentDto.java
git add backend/src/main/java/com/drama/service/CommentService.java
git add backend/src/main/java/com/drama/controller/CommentController.java
git commit -m "feat(backend): Add Comment entity and API

- Comment entity with nested replies support
- CommentRepository with sort options
- CommentService for CRUD operations
- CommentController with REST endpoints
- Support for likes and pinned comments

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 10: Backend - Danmaku Entity and SSE

**Files:**
- Create: `backend/src/main/java/com/drama/entity/Danmaku.java`
- Create: `backend/src/main/java/com/drama/repository/DanmakuRepository.java`
- Create: `backend/src/main/java/com/drama/dto/DanmakuDto.java`
- Create: `backend/src/main/java/com/drama/service/DanmakuService.java`
- Create: `backend/src/main/java/com/drama/controller/DanmakuController.java`
- Create: `backend/src/main/java/com/drama/sse/DanmakuEventPublisher.java`

- [ ] **Step 1: Create Danmaku.java entity**

```java
package com.drama.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "danmaku")
public class Danmaku {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long videoId;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false, length = 500)
    private String content;
    
    @Column(length = 10)
    private String color = "#FFFFFF";
    
    @Column(length = 10)
    private String fontSize = "medium"; // small, medium, large
    
    private Double timestamp; // seconds from start
    
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getVideoId() { return videoId; }
    public void setVideoId(Long videoId) { this.videoId = videoId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public String getFontSize() { return fontSize; }
    public void setFontSize(String fontSize) { this.fontSize = fontSize; }
    
    public Double getTimestamp() { return timestamp; }
    public void setTimestamp(Double timestamp) { this.timestamp = timestamp; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

- [ ] **Step 2: Create DanmakuRepository.java**

```java
package com.drama.repository;

import com.drama.entity.Danmaku;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

public interface DanmakuRepository extends R2dbcRepository<Danmaku, Long> {
    
    Flux<Danmaku> findByVideoIdOrderByTimestampAsc(Long videoId);
}
```

- [ ] **Step 3: Create DanmakuDto.java**

```java
package com.drama.dto;

public record DanmakuDto(
    Long id,
    Long videoId,
    Long userId,
    String content,
    String color,
    String fontSize,
    Double timestamp
) {}
```

- [ ] **Step 4: Create DanmakuEventPublisher.java for SSE**

```java
package com.drama.sse;

import com.drama.dto.DanmakuDto;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class DanmakuEventPublisher {
    
    private final Sinks.Many<DanmakuDto> sink = Sinks.many().multicast().onBackpressureBuffer();
    
    public void publish(DanmakuDto danmaku) {
        sink.tryEmitNext(danmaku);
    }
    
    public Flux<DanmakuDto> getStream(Long videoId) {
        return sink.asFlux()
            .filter(d -> d.videoId().equals(videoId));
    }
}
```

- [ ] **Step 5: Create DanmakuService.java**

```java
package com.drama.service;

import com.drama.dto.DanmakuDto;
import com.drama.entity.Danmaku;
import com.drama.repository.DanmakuRepository;
import com.drama.sse.DanmakuEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class DanmakuService {
    
    private final DanmakuRepository danmakuRepository;
    private final DanmakuEventPublisher eventPublisher;
    
    public DanmakuService(DanmakuRepository danmakuRepository, DanmakuEventPublisher eventPublisher) {
        this.danmakuRepository = danmakuRepository;
        this.eventPublisher = eventPublisher;
    }
    
    public Flux<DanmakuDto> getDanmakuByVideoId(Long videoId) {
        return danmakuRepository.findByVideoIdOrderByTimestampAsc(videoId)
            .map(this::toDto);
    }
    
    public Mono<DanmakuDto> createDanmaku(Long videoId, Long userId, String content, 
                                           String color, String fontSize, Double timestamp) {
        Danmaku danmaku = new Danmaku();
        danmaku.setVideoId(videoId);
        danmaku.setUserId(userId);
        danmaku.setContent(content);
        danmaku.setColor(color != null ? color : "#FFFFFF");
        danmaku.setFontSize(fontSize != null ? fontSize : "medium");
        danmaku.setTimestamp(timestamp);
        
        return danmakuRepository.save(danmaku)
            .map(this::toDto)
            .doOnNext(eventPublisher::publish);
    }
    
    private DanmakuDto toDto(Danmaku danmaku) {
        return new DanmakuDto(
            danmaku.getId(),
            danmaku.getVideoId(),
            danmaku.getUserId(),
            danmaku.getContent(),
            danmaku.getColor(),
            danmaku.getFontSize(),
            danmaku.getTimestamp()
        );
    }
}
```

- [ ] **Step 6: Create DanmakuController.java**

```java
package com.drama.controller;

import com.drama.dto.DanmakuDto;
import com.drama.service.DanmakuService;
import com.drama.sse.DanmakuEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/danmaku")
public class DanmakuController {
    
    private final DanmakuService danmakuService;
    private final DanmakuEventPublisher eventPublisher;
    
    public DanmakuController(DanmakuService danmakuService, DanmakuEventPublisher eventPublisher) {
        this.danmakuService = danmakuService;
        this.eventPublisher = eventPublisher;
    }
    
    @GetMapping("/{videoId}")
    public Flux<DanmakuDto> getDanmaku(@PathVariable Long videoId) {
        return danmakuService.getDanmakuByVideoId(videoId);
    }
    
    @PostMapping
    public Mono<DanmakuDto> createDanmaku(
        @RequestParam Long videoId,
        @RequestParam Long userId,
        @RequestParam String content,
        @RequestParam(required = false) String color,
        @RequestParam(required = false) String fontSize,
        @RequestParam Double timestamp
    ) {
        return danmakuService.createDanmaku(videoId, userId, content, color, fontSize, timestamp);
    }
    
    @GetMapping(value = "/stream/{videoId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<DanmakuDto> streamDanmaku(@PathVariable Long videoId) {
        return eventPublisher.getStream(videoId);
    }
}
```

- [ ] **Step 7: Build and verify**

Run: `cd backend && ./mvnw clean compile`
Expected: BUILD SUCCESS

- [ ] **Step 8: Commit**

```bash
git add backend/src/main/java/com/drama/entity/Danmaku.java
git add backend/src/main/java/com/drama/repository/DanmakuRepository.java
git add backend/src/main/java/com/drama/dto/DanmakuDto.java
git add backend/src/main/java/com/drama/service/DanmakuService.java
git add backend/src/main/java/com/drama/controller/DanmakuController.java
git add backend/src/main/java/com/drama/sse/DanmakuEventPublisher.java
git commit -m "feat(backend): Add Danmaku entity and SSE streaming

- Danmaku entity with color, fontSize, timestamp
- DanmakuRepository for persistence
- DanmakuEventPublisher for real-time SSE
- DanmakuService for CRUD and publishing
- DanmakuController with REST and SSE endpoints

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 11: Android - Danmaku Overlay Component

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/components/DanmakuOverlay.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/components/DanmakuControl.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/model/Danmaku.kt`

- [ ] **Step 1: Create Danmaku.kt domain model**

```kotlin
package com.example.dramaapp.domain.model

data class Danmaku(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val content: String,
    val color: String = "#FFFFFF",
    val fontSize: String = "medium",
    val timestamp: Double,
    var x: Float = 0f,
    var y: Float = 0f
)
```

- [ ] **Step 2: Create DanmakuOverlay.kt**

```kotlin
package com.example.dramaapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.ui.theme.AppleYellow
import com.example.dramaapp.ui.theme.AppleCyan
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class DanmakuSize {
    SMALL, MEDIUM, LARGE
}

@Composable
fun DanmakuOverlay(
    danmakuList: List<Danmaku>,
    isVisible: Boolean,
    fontSize: DanmakuSize,
    transparency: Float,
    modifier: Modifier = Modifier
) {
    if (!isVisible || danmakuList.isEmpty()) return
    
    var animatedDanmaku by remember { mutableStateOf(danmakuList) }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(danmakuList) {
        animatedDanmaku = danmakuList.mapIndexed { index, danmaku ->
            danmaku.copy(
                x = 1080f + (index * 200f), // Stagger start positions
                y = Random.nextInt(50, 350).toFloat() // Random vertical position
            )
        }
        
        scope.launch {
            while (true) {
                animatedDanmaku = animatedDanmaku.map { dm ->
                    dm.copy(x = dm.x - 3f) // Move left
                }.filter { it.x > -500f } // Remove off-screen
                kotlinx.coroutines.delay(16L) // ~60fps
            }
        }
    }
    
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            animatedDanmaku.forEach { danmaku ->
                drawDanmakuText(
                    danmaku = danmaku,
                    fontSize = fontSize,
                    transparency = transparency
                )
            }
        }
    }
}

private fun DrawScope.drawDanmakuText(
    danmaku: Danmaku,
    fontSize: DanmakuSize,
    transparency: Float
) {
    val textSize = when (fontSize) {
        DanmakuSize.SMALL -> 13.sp
        DanmakuSize.MEDIUM -> 16.sp
        DanmakuSize.LARGE -> 20.sp
    }
    
    val textColor = try {
        Color(android.graphics.Color.parseColor(danmaku.color))
            .copy(alpha = transparency)
    } catch (e: Exception) {
        Color.White.copy(alpha = transparency)
    }
    
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = textColor.hashCode()
            textSize = textSize.value * density
            isAntiAlias = true
            setShadowLayer(2f, 1f, 1f, android.graphics.Color.BLACK)
        }
        drawText(danmaku.content, danmaku.x, danmaku.y, paint)
    }
}
```

- [ ] **Step 3: Create DanmakuControl.kt**

```kotlin
package com.example.dramaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.dramaapp.ui.theme.*

@Composable
fun DanmakuControlPanel(
    isVisible: Boolean,
    fontSize: DanmakuSize,
    transparency: Float,
    onVisibilityChange: (Boolean) -> Unit,
    onFontSizeChange: (DanmakuSize) -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "弹幕设置",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "关闭",
                        tint = AppleTextSecondary
                    )
                }
            }
            
            // Visibility toggle
            DanmakuToggleRow(
                label = "弹幕显示",
                checked = isVisible,
                onCheckedChange = onVisibilityChange
            )
            
            // Font size selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "弹幕字号",
                    color = AppleTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DanmakuSizeButton(
                        text = "小",
                        selected = fontSize == DanmakuSize.SMALL,
                        onClick = { onFontSizeChange(DanmakuSize.SMALL) }
                    )
                    DanmakuSizeButton(
                        text = "中",
                        selected = fontSize == DanmakuSize.MEDIUM,
                        onClick = { onFontSizeChange(DanmakuSize.MEDIUM) }
                    )
                    DanmakuSizeButton(
                        text = "大",
                        selected = fontSize == DanmakuSize.LARGE,
                        onClick = { onFontSizeChange(DanmakuSize.LARGE) }
                    )
                }
            }
            
            // Transparency slider
            Column {
                Text(
                    text = "弹幕透明度",
                    color = AppleTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Slider(
                        value = transparency,
                        onValueChange = onTransparencyChange,
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AppleBlue
                        )
                    )
                    Text(
                        text = "${(transparency * 100).toInt()}%",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun DanmakuToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = AppleTextSecondary,
            style = MaterialTheme.typography.bodySmall
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppleBlue
            )
        )
    }
}

@Composable
private fun DanmakuSizeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (selected) AppleBlue else Color(0xFF333333)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = Color.White,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
```

- [ ] **Step 4: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/components/DanmakuOverlay.kt
git add android/app/src/main/java/com/example/dramaapp/ui/components/DanmakuControl.kt
git add android/app/src/main/java/com/example/dramaapp/domain/model/Danmaku.kt
git commit -m "feat(android): Add Danmaku overlay and control panel

- Danmaku model with position animation
- DanmakuOverlay Canvas component
- DanmakuControlPanel with visibility, size, transparency
- Apple-style dark theme control panel

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 12: Android - Comment Bottom Sheet

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/components/CommentSheet.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/components/CommentItem.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/model/Comment.kt`

- [ ] **Step 1: Create Comment.kt domain model**

```kotlin
package com.example.dramaapp.domain.model

import java.time.LocalDateTime

data class Comment(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val userName: String,
    val userAvatar: String?,
    val content: String,
    val parentId: Long?,
    val replyToUserId: Long?,
    val replyToUserName: String?,
    val likes: Int,
    val isPinned: Boolean,
    val createdAt: LocalDateTime,
    val replies: List<Comment> = emptyList()
)
```

- [ ] **Step 2: Create CommentItem.kt**

```kotlin
package com.example.dramaapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.ui.theme.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun CommentItem(
    comment: Comment,
    onLikeClick: () -> Unit,
    onReplyClick: () -> Unit,
    modifier: Modifier = Modifier,
    isReply: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Avatar
        Surface(
            modifier = Modifier
                .size(if (isReply) 28.dp else 40.dp)
                .clip(CircleShape),
            color = AppleBlue
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = comment.userName.firstOrNull()?.toString() ?: "匿",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isReply) 12.sp else 16.sp
                )
            }
        }
        
        Column(modifier = Modifier.weight(1f)) {
            // Username + pinned tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = comment.userName,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (isReply) 13.sp else 14.sp,
                    color = AppleTextPrimary
                )
                if (comment.isPinned) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = AppleBackground
                    ) {
                        Text(
                            text = "UP主置顶",
                            fontSize = 11.sp,
                            color = AppleBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            
            // Content
            Text(
                text = comment.content,
                fontSize = if (isReply) 13.sp else 14.sp,
                color = AppleTextPrimary,
                modifier = Modifier.padding(top = 8.dp),
                lineHeight = 20.sp
            )
            
            // Actions
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = formatTime(comment.createdAt),
                    fontSize = 12.sp,
                    color = AppleTextSecondary
                )
                
                // Like
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = "点赞",
                        tint = AppleRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatCount(comment.likes),
                        fontSize = 12.sp,
                        color = AppleTextSecondary
                    )
                }
                
                // Reply
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "回复",
                        tint = AppleTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "回复",
                        fontSize = 12.sp,
                        color = AppleTextSecondary
                    )
                }
            }
            
            // Nested replies
            if (comment.replies.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = MaterialTheme.shapes.small,
                    color = AppleBackground
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        comment.replies.take(2).forEach { reply ->
                            CommentItem(
                                comment = reply,
                                onLikeClick = { /* TODO */ },
                                onReplyClick = { /* TODO */ },
                                isReply = true
                            )
                        }
                        if (comment.replies.size > 2) {
                            TextButton(onClick = { /* TODO: Show more replies */ }) {
                                Text(
                                    text = "查看更多 ${comment.replies.size - 2} 条回复",
                                    fontSize = 13.sp,
                                    color = AppleBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(time: LocalDateTime): String {
    val now = LocalDateTime.now()
    val diff = java.time.Duration.between(time, now)
    
    return when {
        diff.toMinutes() < 60 -> "${diff.toMinutes()}分钟前"
        diff.toHours() < 24 -> "${diff.toHours()}小时前"
        diff.toDays() < 7 -> "${diff.toDays()}天前"
        else -> time.format(DateTimeFormatter.ofPattern("MM-dd"))
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 10000 -> "${count / 10000}.${(count % 10000) / 1000}万"
        count >= 1000 -> "${count / 1000}.${(count % 1000) / 100}k"
        else -> count.toString()
    }
}
```

- [ ] **Step 3: Create CommentSheet.kt**

```kotlin
package com.example.dramaapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentBottomSheet(
    comments: List<Comment>,
    commentCount: Int,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortByHot by remember { mutableStateOf(true) }
    var inputText by remember { mutableStateOf("") }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(600.dp)
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AppleCardBackground
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "评论",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppleTextPrimary
                    )
                    Text(
                        text = "($commentCount)",
                        fontSize = 14.sp,
                        color = AppleTextSecondary
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sort toggle
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "最热",
                            fontSize = 14.sp,
                            color = if (sortByHot) AppleBlue else AppleTextSecondary,
                            fontWeight = if (sortByHot) FontWeight.Medium else FontWeight.Normal
                        )
                        Text(
                            text = "最新",
                            fontSize = 14.sp,
                            color = if (!sortByHot) AppleBlue else AppleTextSecondary,
                            fontWeight = if (!sortByHot) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "关闭",
                            tint = AppleTextSecondary
                        )
                    }
                }
            }
        }
        
        HorizontalDivider(color = AppleDivider)
        
        // Comment list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(comments, key = { it.id }) { comment ->
                CommentItem(
                    comment = comment,
                    onLikeClick = { /* TODO */ },
                    onReplyClick = { /* TODO */ }
                )
            }
        }
        
        HorizontalDivider(color = AppleDivider)
        
        // Input bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AppleCardBackground
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = AppleBackground
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "发一条友善的评论吧",
                                color = AppleTextSecondary,
                                fontSize = 14.sp
                            )
                        }
                        // Hidden text field for actual input
                    }
                }
                
                // Emoji button
                Icon(
                    Icons.Filled.Face,
                    contentDescription = "表情",
                    tint = AppleTextSecondary,
                    modifier = Modifier.size(22.dp)
                )
                
                // Send button
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendComment(inputText)
                            inputText = ""
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = AppleBlue
                    )
                ) {
                    Icon(
                        Icons.Filled.Send,
                        contentDescription = "发送",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 4: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/components/CommentSheet.kt
git add android/app/src/main/java/com/example/dramaapp/ui/components/CommentItem.kt
git add android/app/src/main/java/com/example/dramaapp/domain/model/Comment.kt
git commit -m "feat(android): Add Comment bottom sheet and item component

- Comment model with nested replies
- CommentItem with avatar, content, likes, replies
- CommentBottomSheet with hot/newest sort
- Input bar with emoji and send buttons

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 13: Database Migration

**Files:**
- Create SQL migration script for new tables

- [ ] **Step 1: Create database migration SQL**

```sql
-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(16) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    security_question VARCHAR(100) NOT NULL DEFAULT '您的出生城市是？',
    security_answer_hash VARCHAR(255) NOT NULL,
    avatar VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create comments table
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    video_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content VARCHAR(1000) NOT NULL,
    parent_id BIGINT,
    reply_to_user_id BIGINT,
    likes INT DEFAULT 0,
    is_pinned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_video_id (video_id),
    INDEX idx_parent_id (parent_id)
);

-- Create danmaku table
CREATE TABLE IF NOT EXISTS danmaku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    video_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content VARCHAR(500) NOT NULL,
    color VARCHAR(10) DEFAULT '#FFFFFF',
    font_size VARCHAR(10) DEFAULT 'medium',
    timestamp DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_video_id (video_id),
    INDEX idx_timestamp (timestamp)
);
```

- [ ] **Step 2: Commit migration script**

```bash
git add backend/src/main/resources/db/migration/
git commit -m "feat(db): Add migration scripts for users, comments, danmaku

- users table with security question
- comments table with nested replies support
- danmaku table with color, fontSize, timestamp

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 14: Hilt DI Module for Auth

**Files:**
- Modify: `android/app/src/main/java/com/example/dramaapp/di/NetworkModule.kt`
- Modify: `android/app/src/main/java/com/example/dramaapp/di/RepositoryModule.kt`

- [ ] **Step 1: Add AuthApi to NetworkModule.kt**

In the NetworkModule, add:

```kotlin
// Add to NetworkModule.kt
@Provides
@Singleton
fun provideAuthApi(retrofit: Retrofit): AuthApi {
    return retrofit.create(AuthApi::class.java)
}
```

- [ ] **Step 2: Add AuthRepository binding to RepositoryModule.kt**

In RepositoryModule, add:

```kotlin
// Add to RepositoryModule.kt
@Binds
@Singleton
fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
```

- [ ] **Step 3: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/di/NetworkModule.kt
git add android/app/src/main/java/com/example/dramaapp/di/RepositoryModule.kt
git commit -m "feat(android): Add Hilt DI modules for auth

- Add AuthApi provider in NetworkModule
- Add AuthRepository binding in RepositoryModule

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 15: Android - Recover Password Screen

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/auth/RecoverScreen.kt`

- [ ] **Step 1: Create RecoverScreen.kt**

```kotlin
package com.example.dramaapp.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoverScreen(
    onNavigateToLogin: () -> Unit,
    onRecoverSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var securityAnswer by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    val uiState by viewModel.uiState.collectAsState()
    var securityQuestion by remember { mutableStateOf<String?>(null) }
    var step by remember { mutableStateOf(1) } // 1: enter username, 2: answer + new password
    
    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthViewModel.AuthState.SecurityQuestionLoaded -> {
                val state = uiState as AuthViewModel.AuthState.SecurityQuestionLoaded
                securityQuestion = state.question
                step = 2
            }
            is AuthViewModel.AuthState.Success -> {
                onRecoverSuccess()
            }
            else -> {}
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppleBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "找回密码",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AppleTextPrimary
            )
            
            Text(
                text = "通过密保问题重置密码",
                fontSize = 14.sp,
                color = AppleTextSecondary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    if (step == 1) {
                        // Step 1: Enter username
                        Text(
                            text = "用户名",
                            fontSize = 13.sp,
                            color = AppleTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            placeholder = { Text("请输入用户名", color = AppleTextSecondary) },
                            leadingIcon = { Icon(Icons.Filled.Person, null, tint = AppleTextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppleBlue,
                                unfocusedBorderColor = AppleDivider,
                                focusedContainerColor = AppleBackground,
                                unfocusedContainerColor = AppleBackground
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Button(
                            onClick = {
                                if (username.isNotBlank()) {
                                    viewModel.loadSecurityQuestion(username)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)
                        ) {
                            if (uiState is AuthViewModel.AuthState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            } else {
                                Text("下一步", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        // Step 2: Answer security question + new password
                        Text(
                            text = "用户名",
                            fontSize = 13.sp,
                            color = AppleTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = AppleBackground
                        ) {
                            Text(
                                text = username,
                                modifier = Modifier.padding(12.dp),
                                color = AppleTextPrimary,
                                fontSize = 15.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Security question (read-only)
                        Text(
                            text = "密保问题",
                            fontSize = 13.sp,
                            color = AppleTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = AppleBackground
                        ) {
                            Text(
                                text = securityQuestion ?: "",
                                modifier = Modifier.padding(12.dp),
                                color = AppleTextPrimary,
                                fontSize = 15.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Security answer
                        Text(
                            text = "密保答案",
                            fontSize = 13.sp,
                            color = AppleTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = securityAnswer,
                            onValueChange = { securityAnswer = it },
                            placeholder = { Text("请输入密保答案", color = AppleTextSecondary) },
                            leadingIcon = { Icon(Icons.Filled.Edit, null, tint = AppleTextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppleBlue,
                                unfocusedBorderColor = AppleDivider,
                                focusedContainerColor = AppleBackground,
                                unfocusedContainerColor = AppleBackground
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // New password
                        Text(
                            text = "新密码",
                            fontSize = 13.sp,
                            color = AppleTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            placeholder = { Text("设置新密码（6-20位）", color = AppleTextSecondary) },
                            leadingIcon = { Icon(Icons.Filled.Lock, null, tint = AppleTextSecondary) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        null, tint = AppleTextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppleBlue,
                                unfocusedBorderColor = AppleDivider,
                                focusedContainerColor = AppleBackground,
                                unfocusedContainerColor = AppleBackground
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Button(
                            onClick = {
                                if (securityAnswer.isNotBlank() && newPassword.length in 6..20) {
                                    viewModel.recoverPassword(username, securityAnswer, newPassword)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)
                        ) {
                            if (uiState is AuthViewModel.AuthState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            } else {
                                Text("验 证", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    
                    // Error message
                    if (uiState is AuthViewModel.AuthState.Error) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = (uiState as AuthViewModel.AuthState.Error).message,
                            color = AppleRed,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "返回登录",
                            fontSize = 14.sp,
                            color = AppleBlue
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
```

- [ ] **Step 2: Add Recover route to NavGraph**

In `NavGraph.kt`, add:

```kotlin
composable(route = Screen.Recover.route) {
    RecoverScreen(
        onNavigateToLogin = { navController.popBackStack() },
        onRecoverSuccess = {
            navController.popBackStack()
            navController.navigate(Screen.Login.route)
        }
    )
}
```

- [ ] **Step 3: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/auth/RecoverScreen.kt
git add android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt
git commit -m "feat(android): Add RecoverScreen for password recovery

- Two-step flow: enter username, then answer + new password
- Displays user's security question from backend
- Apple-style form design
- Navigation back to login

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 16: Android - Comment Data Layer

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/api/CommentApi.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/dto/CommentDto.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/repository/CommentRepository.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/repository/CommentRepositoryImpl.kt`

- [ ] **Step 1: Create CommentDto.kt**

```kotlin
package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CommentDto(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val userName: String,
    val userAvatar: String? = null,
    val content: String,
    val parentId: Long? = null,
    val replyToUserId: Long? = null,
    val replyToUserName: String? = null,
    val likes: Int = 0,
    val isPinned: Boolean = false,
    val createdAt: String,
    val replies: List<CommentDto>? = null
)
```

- [ ] **Step 2: Create CommentApi.kt**

```kotlin
package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.CommentDto
import retrofit2.http.*

interface CommentApi {
    
    @GET("api/comments/{videoId}")
    suspend fun getComments(
        @Path("videoId") videoId: Long,
        @Query("sortBy") sortBy: String = "hot"
    ): List<CommentDto>
    
    @POST("api/comments")
    suspend fun createComment(
        @Query("videoId") videoId: Long,
        @Query("userId") userId: Long,
        @Query("content") content: String,
        @Query("parentId") parentId: Long? = null,
        @Query("replyToUserId") replyToUserId: Long? = null
    ): CommentDto
    
    @POST("api/comments/{id}/like")
    suspend fun likeComment(@Path("id") commentId: Long)
}
```

- [ ] **Step 3: Create CommentRepository.kt**

```kotlin
package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Comment

interface CommentRepository {
    suspend fun getComments(videoId: Long, sortBy: String = "hot"): Result<List<Comment>>
    suspend fun createComment(videoId: Long, userId: Long, content: String, parentId: Long? = null): Result<Comment>
    suspend fun likeComment(commentId: Long): Result<Unit>
}
```

- [ ] **Step 4: Create CommentRepositoryImpl.kt**

```kotlin
package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.CommentApi
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.repository.CommentRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentRepositoryImpl @Inject constructor(
    private val commentApi: CommentApi
) : CommentRepository {
    
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    
    override suspend fun getComments(videoId: Long, sortBy: String): Result<List<Comment>> {
        return try {
            val dtos = commentApi.getComments(videoId, sortBy)
            val comments = dtos.map { it.toDomain() }
            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createComment(videoId: Long, userId: Long, content: String, parentId: Long?): Result<Comment> {
        return try {
            val dto = commentApi.createComment(videoId, userId, content, parentId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun likeComment(commentId: Long): Result<Unit> {
        return try {
            commentApi.likeComment(commentId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun CommentDto.toDomain(): Comment {
        return Comment(
            id = id,
            videoId = videoId,
            userId = userId,
            userName = userName,
            userAvatar = userAvatar,
            content = content,
            parentId = parentId,
            replyToUserId = replyToUserId,
            replyToUserName = replyToUserName,
            likes = likes,
            isPinned = isPinned,
            createdAt = try {
                LocalDateTime.parse(createdAt, formatter)
            } catch (e: Exception) {
                LocalDateTime.now()
            },
            replies = replies?.map { it.toDomain() } ?: emptyList()
        )
    }
}
```

- [ ] **Step 5: Add CommentApi and CommentRepository to DI**

In `NetworkModule.kt` add:
```kotlin
@Provides
@Singleton
fun provideCommentApi(retrofit: Retrofit): CommentApi {
    return retrofit.create(CommentApi::class.java)
}
```

In `RepositoryModule.kt` add:
```kotlin
@Binds
@Singleton
fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository
```

- [ ] **Step 6: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/data/remote/api/CommentApi.kt
git add android/app/src/main/java/com/example/dramaapp/data/remote/dto/CommentDto.kt
git add android/app/src/main/java/com/example/dramaapp/domain/repository/CommentRepository.kt
git add android/app/src/main/java/com/example/dramaapp/data/repository/CommentRepositoryImpl.kt
git add android/app/src/main/java/com/example/dramaapp/di/NetworkModule.kt
git add android/app/src/main/java/com/example/dramaapp/di/RepositoryModule.kt
git commit -m "feat(android): Add comment data layer

- CommentApi for CRUD + like endpoints
- CommentDto with serialization
- CommentRepository interface and implementation
- Hilt DI bindings

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 17: Android - Danmaku Data Layer

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/api/DanmakuApi.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/dto/DanmakuDto.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/repository/DanmakuRepository.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/repository/DanmakuRepositoryImpl.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/sse/DanmakuSseClient.kt`

- [ ] **Step 1: Create DanmakuDto.kt**

```kotlin
package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class DanmakuDto(
    val id: Long,
    val videoId: Long,
    val userId: Long,
    val content: String,
    val color: String = "#FFFFFF",
    val fontSize: String = "medium",
    val timestamp: Double
)
```

- [ ] **Step 2: Create DanmakuApi.kt**

```kotlin
package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.DanmakuDto
import retrofit2.http.*

interface DanmakuApi {
    
    @GET("api/danmaku/{videoId}")
    suspend fun getDanmaku(@Path("videoId") videoId: Long): List<DanmakuDto>
    
    @POST("api/danmaku")
    suspend fun createDanmaku(
        @Query("videoId") videoId: Long,
        @Query("userId") userId: Long,
        @Query("content") content: String,
        @Query("color") color: String? = null,
        @Query("fontSize") fontSize: String? = null,
        @Query("timestamp") timestamp: Double
    ): DanmakuDto
}
```

- [ ] **Step 3: Create DanmakuSseClient.kt**

```kotlin
package com.example.dramaapp.data.remote.sse

import com.example.dramaapp.data.remote.dto.DanmakuDto
import com.example.dramaapp.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.Json
import okhttp3.*
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DanmakuSseClient @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    fun streamDanmaku(videoId: Long): Flow<DanmakuDto> = callbackFlow {
        val request = Request.Builder()
            .url("${Constants.BASE_URL}/api/danmaku/stream/$videoId")
            .build()
        
        val factory = EventSources.createFactory(client)
        val eventSource = factory.newEventSource(request, object : EventSourceListener() {
            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                try {
                    val danmaku = json.decodeFromString<DanmakuDto>(data)
                    trySend(danmaku)
                } catch (e: Exception) {
                    // Ignore parse errors
                }
            }
            
            override fun onClosed(eventSource: EventSource) {
                close()
            }
            
            override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) {
                close(t)
            }
        })
        
        awaitClose {
            eventSource.cancel()
        }
    }
}
```

- [ ] **Step 4: Create DanmakuRepository.kt**

```kotlin
package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.Danmaku
import kotlinx.coroutines.flow.Flow

interface DanmakuRepository {
    suspend fun getDanmaku(videoId: Long): Result<List<Danmaku>>
    suspend fun sendDanmaku(videoId: Long, userId: Long, content: String, color: String?, fontSize: String?, timestamp: Double): Result<Danmaku>
    fun streamDanmaku(videoId: Long): Flow<Danmaku>
}
```

- [ ] **Step 5: Create DanmakuRepositoryImpl.kt**

```kotlin
package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.DanmakuApi
import com.example.dramaapp.data.remote.sse.DanmakuSseClient
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.repository.DanmakuRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DanmakuRepositoryImpl @Inject constructor(
    private val danmakuApi: DanmakuApi,
    private val danmakuSseClient: DanmakuSseClient
) : DanmakuRepository {
    
    override suspend fun getDanmaku(videoId: Long): Result<List<Danmaku>> {
        return try {
            val dtos = danmakuApi.getDanmaku(videoId)
            Result.success(dtos.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun sendDanmaku(videoId: Long, userId: Long, content: String, color: String?, fontSize: String?, timestamp: Double): Result<Danmaku> {
        return try {
            val dto = danmakuApi.createDanmaku(videoId, userId, content, color, fontSize, timestamp)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun streamDanmaku(videoId: Long): Flow<Danmaku> {
        return danmakuSseClient.streamDanmaku(videoId).map { it.toDomain() }
    }
    
    private fun com.example.dramaapp.data.remote.dto.DanmakuDto.toDomain(): Danmaku {
        return Danmaku(
            id = id,
            videoId = videoId,
            userId = userId,
            content = content,
            color = color,
            fontSize = fontSize,
            timestamp = timestamp
        )
    }
}
```

- [ ] **Step 6: Add DanmakuApi and DanmakuRepository to DI**

In `NetworkModule.kt` add:
```kotlin
@Provides
@Singleton
fun provideDanmakuApi(retrofit: Retrofit): DanmakuApi {
    return retrofit.create(DanmakuApi::class.java)
}
```

In `RepositoryModule.kt` add:
```kotlin
@Binds
@Singleton
fun bindDanmakuRepository(impl: DanmakuRepositoryImpl): DanmakuRepository
```

- [ ] **Step 7: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 8: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/data/remote/api/DanmakuApi.kt
git add android/app/src/main/java/com/example/dramaapp/data/remote/dto/DanmakuDto.kt
git add android/app/src/main/java/com/example/dramaapp/data/remote/sse/DanmakuSseClient.kt
git add android/app/src/main/java/com/example/dramaapp/domain/repository/DanmakuRepository.kt
git add android/app/src/main/java/com/example/dramaapp/data/repository/DanmakuRepositoryImpl.kt
git add android/app/src/main/java/com/example/dramaapp/di/NetworkModule.kt
git add android/app/src/main/java/com/example/dramaapp/di/RepositoryModule.kt
git commit -m "feat(android): Add danmaku data layer with SSE streaming

- DanmakuApi for REST endpoints
- DanmakuDto with serialization
- DanmakuSseClient for real-time streaming
- DanmakuRepository interface and implementation
- Hilt DI bindings

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 18: Full-Screen Player Integration

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/player/FullPlayerScreen.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/player/FullPlayerViewModel.kt`

- [ ] **Step 1: Create FullPlayerViewModel.kt**

```kotlin
package com.example.dramaapp.ui.screen.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Danmaku
import com.example.dramaapp.domain.model.Comment
import com.example.dramaapp.domain.repository.CommentRepository
import com.example.dramaapp.domain.repository.DanmakuRepository
import com.example.dramaapp.ui.components.DanmakuSize
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FullPlayerViewModel @Inject constructor(
    private val danmakuRepository: DanmakuRepository,
    private val commentRepository: CommentRepository
) : ViewModel() {
    
    private val _danmakuList = MutableStateFlow<List<Danmaku>>(emptyList())
    val danmakuList: StateFlow<List<Danmaku>> = _danmakuList.asStateFlow()
    
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()
    
    private val _commentCount = MutableStateFlow(0)
    val commentCount: StateFlow<Int> = _commentCount.asStateFlow()
    
    private val _danmakuVisible = MutableStateFlow(true)
    val danmakuVisible: StateFlow<Boolean> = _danmakuVisible.asStateFlow()
    
    private val _danmakuSize = MutableStateFlow(DanmakuSize.MEDIUM)
    val danmakuSize: StateFlow<DanmakuSize> = _danmakuSize.asStateFlow()
    
    private val _danmakuTransparency = MutableStateFlow(0.6f)
    val danmakuTransparency: StateFlow<Float> = _danmakuTransparency.asStateFlow()
    
    private val _showDanmakuControl = MutableStateFlow(false)
    val showDanmakuControl: StateFlow<Boolean> = _showDanmakuControl.asStateFlow()
    
    private val _showComments = MutableStateFlow(false)
    val showComments: StateFlow<Boolean> = _showComments.asStateFlow()
    
    fun loadDanmaku(videoId: Long) {
        viewModelScope.launch {
            danmakuRepository.getDanmaku(videoId)
                .onSuccess { _danmakuList.value = it }
        }
    }
    
    fun startDanmakuStream(videoId: Long) {
        viewModelScope.launch {
            danmakuRepository.streamDanmaku(videoId).collect { newDanmaku ->
                _danmakuList.value = _danmakuList.value + newDanmaku
            }
        }
    }
    
    fun sendDanmaku(videoId: Long, userId: Long, content: String, timestamp: Double) {
        viewModelScope.launch {
            danmakuRepository.sendDanmaku(videoId, userId, content, null, _danmakuSize.value.name.lowercase(), timestamp)
        }
    }
    
    fun loadComments(videoId: Long) {
        viewModelScope.launch {
            commentRepository.getComments(videoId)
                .onSuccess { 
                    _comments.value = it
                    _commentCount.value = it.size
                }
        }
    }
    
    fun sendComment(videoId: Long, userId: Long, content: String) {
        viewModelScope.launch {
            commentRepository.createComment(videoId, userId, content)
                .onSuccess { loadComments(videoId) }
        }
    }
    
    fun toggleDanmakuVisibility() { _danmakuVisible.value = !_danmakuVisible.value }
    fun setDanmakuSize(size: DanmakuSize) { _danmakuSize.value = size }
    fun setDanmakuTransparency(value: Float) { _danmakuTransparency.value = value }
    fun toggleDanmakuControl() { _showDanmakuControl.value = !_showDanmakuControl.value }
    fun toggleComments() { _showComments.value = !_showComments.value }
}
```

- [ ] **Step 2: Create FullPlayerScreen.kt**

```kotlin
package com.example.dramaapp.ui.screen.player

import android.view.ViewGroup
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dramaapp.player.ExoPlayerManager
import com.example.dramaapp.ui.components.*
import com.example.dramaapp.ui.theme.*
import com.google.android.exoplayer2.ui.PlayerView

@Composable
fun FullPlayerScreen(
    videoId: Long,
    videoTitle: String,
    onBack: () -> Unit,
    viewModel: FullPlayerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val danmakuList by viewModel.danmakuList.collectAsState()
    val danmakuVisible by viewModel.danmakuVisible.collectAsState()
    val danmakuSize by viewModel.danmakuSize.collectAsState()
    val danmakuTransparency by viewModel.danmakuTransparency.collectAsState()
    val showDanmakuControl by viewModel.showDanmakuControl.collectAsState()
    val showComments by viewModel.showComments.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val commentCount by viewModel.commentCount.collectAsState()
    
    var isPlaying by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }
    
    LaunchedEffect(videoId) {
        viewModel.loadDanmaku(videoId)
        viewModel.loadComments(videoId)
    }
    
    val exoPlayer = remember { ExoPlayerManager.initializePlayer(context) }
    
    DisposableEffect(Unit) {
        ExoPlayerManager.setPositionCallback { _ -> }
        ExoPlayerManager.play()
        viewModel.startDanmakuStream(videoId)
        
        onDispose {
            ExoPlayerManager.release()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // ExoPlayer
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = false
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        
        // Danmaku overlay
        DanmakuOverlay(
            danmakuList = danmakuList,
            isVisible = danmakuVisible,
            fontSize = danmakuSize,
            transparency = danmakuTransparency,
            modifier = Modifier.fillMaxSize()
        )
        
        // Controls overlay (tap to toggle)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, "返回", tint = Color.White)
                        }
                        Text(
                            text = videoTitle,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
                
                // Center play/pause
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "暂停" else "播放",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Bottom bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart),
                    color = Color.Black.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(Icons.Filled.SkipPrevious, null, tint = Color.White)
                        Icon(
                            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            null, tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Icon(Icons.Filled.SkipNext, null, tint = Color.White)
                        
                        Spacer(modifier = Modifier.weight(1f))
                        
                        // Danmaku toggle
                        Surface(
                            onClick = { viewModel.toggleDanmakuControl() },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LiveTv,
                                    contentDescription = "弹幕",
                                    tint = if (danmakuVisible) AppleCyan else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "弹幕",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        
                        // Comment button
                        IconButton(onClick = { viewModel.toggleComments() }) {
                            Icon(
                                Icons.Filled.ChatBubble,
                                contentDescription = "评论",
                                tint = Color.White
                            )
                        }
                        
                        // Fullscreen
                        Icon(Icons.Filled.Fullscreen, null, tint = Color.White)
                    }
                }
            }
        }
        
        // Danmaku control panel
        AnimatedVisibility(
            visible = showDanmakuControl,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            DanmakuControlPanel(
                isVisible = danmakuVisible,
                fontSize = danmakuSize,
                transparency = danmakuTransparency,
                onVisibilityChange = { viewModel.toggleDanmakuVisibility() },
                onFontSizeChange = { viewModel.setDanmakuSize(it) },
                onTransparencyChange = { viewModel.setDanmakuTransparency(it) },
                onDismiss = { viewModel.toggleDanmakuControl() }
            )
        }
        
        // Comment bottom sheet
        AnimatedVisibility(
            visible = showComments,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertical(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                color = Color.White
            ) {
                CommentBottomSheet(
                    comments = comments,
                    commentCount = commentCount,
                    onDismiss = { viewModel.toggleComments() },
                    onSendComment = { content ->
                        viewModel.sendComment(videoId, 1L, content)
                    }
                )
            }
        }
    }
}
```

- [ ] **Step 3: Update NavGraph to use FullPlayerScreen**

In `NavGraph.kt`, update the video player route:

```kotlin
composable(
    route = Screen.VideoPlayer.route + "/{videoId}",
    arguments = listOf(navArgument("videoId") { type = NavType.LongType })
) { backStackEntry ->
    val videoId = backStackEntry.arguments?.getLong("videoId") ?: 0L
    FullPlayerScreen(
        videoId = videoId,
        videoTitle = "", // TODO: Pass from navigation args
        onBack = { navController.popBackStack() }
    )
}
```

- [ ] **Step 4: Build and verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/player/FullPlayerScreen.kt
git add android/app/src/main/java/com/example/dramaapp/ui/screen/player/FullPlayerViewModel.kt
git add android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt
git commit -m "feat(android): Add full-screen player with danmaku and comments

- FullPlayerViewModel manages danmaku and comment state
- FullPlayerScreen integrates ExoPlayer + DanmakuOverlay
- Controls overlay with play/pause, danmaku toggle, comment button
- DanmakuControlPanel popup
- CommentBottomSheet integration

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Summary

This plan covers:
1. **UI Theme** (Task 1) - Apple-style colors and typography
2. **Video Card** (Task 2) - Apple-style video card component
3. **Home Screen** (Task 3) - Redesigned home with new theme
4. **Backend Auth** (Tasks 4-5) - User entity, service, controller with BCrypt
5. **Android Auth Data** (Task 6) - AuthApi, DTOs, repositories, preferences
6. **Login Screen** (Task 7) - Apple-style login UI
7. **Register Screen** (Task 8) - With fixed security question
8. **Backend Comments** (Task 9) - Entity, service, controller
9. **Backend Danmaku** (Task 10) - Entity, SSE streaming
10. **Android Danmaku Components** (Task 11) - Overlay and control panel
11. **Android Comment Components** (Task 12) - Bottom sheet and item
12. **Database Migration** (Task 13) - SQL scripts
13. **DI Modules** (Task 14) - Hilt bindings
14. **Recover Password Screen** (Task 15) - Two-step recovery flow
15. **Comment Data Layer** (Task 16) - API, DTO, repository
16. **Danmaku Data Layer** (Task 17) - API, SSE client, repository
17. **Full-Screen Player** (Task 18) - Integration of all components

Each task follows incremental development with:
- Complete code in every step
- Build verification after each task
- Frequent commits with descriptive messages
