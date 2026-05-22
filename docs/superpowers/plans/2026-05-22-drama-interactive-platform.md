# Drama Interactive Platform Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a short drama interactive platform with real-time highlight interactions and story branching capabilities for Android client + Spring Boot backend.

**Architecture:** Event-driven architecture with SSE real-time push, Bean-based decoupling for services, MVVM + Clean Architecture for Android client.

**Tech Stack:** Spring Boot 3.x + WebFlux + MySQL + Redis (backend), Kotlin + Jetpack Compose + Hilt + ExoPlayer (Android)

---

## Phase 1: Backend Foundation (Week 1-2)

### Task 1: Initialize Spring Boot Project
- [ ] Create Maven project structure with pom.xml
- [ ] Configure application.yml (MySQL, Redis, WebFlux)
- [ ] Create main application class
- [ ] Initialize Git repository

### Task 2: Create Database Entities
- [ ] Write tests for Series entity
- [ ] Create Series entity (@Entity, @Table, fields: id, title, coverUrl, description, totalEpisodes, status, createdAt, updatedAt)
- [ ] Create Video entity (fields: id, seriesId, episode, title, videoUrl, duration, status, createdAt; @ManyToOne Series)
- [ ] Create Highlight entity (fields: id, videoId, timestamp, duration, type, title, description, interactionType, config; @ManyToOne Video)
- [ ] Create Branch entity (fields: id, videoId, timestamp, title, type, isActive, createdAt; @OneToMany BranchOption)
- [ ] Create BranchOption entity (fields: id, branchId, optionText, contentUrl, promptTemplate, sortOrder; @ManyToOne Branch)
- [ ] Create Interaction entity (fields: id, highlightId, userId, interactionType, content, createdAt; @ManyToOne Highlight)
- [ ] Run all entity tests and verify passing
- [ ] Commit entities

### Task 3: Create Repository Layer
- [ ] Write test for SeriesRepository (test save and findById)
- [ ] Create SeriesRepository (extends JpaRepository<Series, Long>)
- [ ] Create VideoRepository (extends JpaRepository<Video, Long>, method: findBySeriesId)
- [ ] Create HighlightRepository (extends JpaRepository<Highlight, Long>, method: findByVideoIdOrderByTimestamp)
- [ ] Create BranchRepository (extends JpaRepository<Branch, Long>, method: findByVideoIdAndIsActiveTrueOrderByTimestamp)
- [ ] Create BranchOptionRepository (extends JpaRepository<BranchOption, Long>, method: findByBranchIdOrderBySortOrder)
- [ ] Create InteractionRepository (extends JpaRepository<Interaction, Long>, methods: countByHighlightId, countByHighlightIdGroupByType)
- [ ] Run repository tests
- [ ] Commit repositories

### Task 4: Create DTO Classes
- [ ] Create SeriesDto (fields matching Series entity)
- [ ] Create VideoDto (fields matching Video entity)
- [ ] Create HighlightDto (fields matching Highlight entity)
- [ ] Create BranchDto (fields: id, videoId, timestamp, title, type, options: List<BranchOptionDto>)
- [ ] Create BranchOptionDto (fields: id, optionText, contentUrl, sortOrder)
- [ ] Create InteractionDto (fields matching Interaction entity)
- [ ] Create InteractionStatsDto (fields: highlightId, interactionType, count)
- [ ] Commit DTOs

### Task 5: Create Service Interfaces
- [ ] Create VideoService interface (methods: getAllVideos(): Flux<VideoDto>, getVideoById(Long): Mono<VideoDto>, getVideosBySeriesId(Long): Flux<VideoDto>)
- [ ] Create HighlightService interface (methods: getHighlightsByVideoId(Long): Flux<HighlightDto>, getHighlightById(Long): Mono<HighlightDto>)
- [ ] Create BranchService interface (methods: getBranchesByVideoId(Long): Flux<BranchDto>, getBranchById(Long): Mono<BranchDto>)
- [ ] Create InteractionService interface (methods: createInteraction, streamInteractionEvents, getInteractionCount)
- [ ] Commit service interfaces

### Task 6: Implement Service Layer
- [ ] Write test for VideoService (mock repository, test getAllVideos returns Flux)
- [ ] Implement VideoServiceImpl (inject VideoRepository, wrap JPA calls in Mono.fromCallable with Schedulers.boundedElastic(), implement toDto mapper)
- [ ] Implement HighlightServiceImpl (inject HighlightRepository, same reactive wrapper pattern)
- [ ] Implement BranchServiceImpl (inject BranchRepository and BranchOptionRepository, fetch options in toDto)
- [ ] Implement InteractionServiceImpl (inject InteractionRepository, implement create with save, implement getInteractionCount)
- [ ] Run all service tests
- [ ] Commit service implementations

---

## Phase 2: REST API Controllers (Week 2)

### Task 7: Create Video Controller
- [ ] Write test for VideoController (test GET /api/videos returns list, test GET /api/videos/{id} returns single video)
- [ ] Implement VideoController (@RestController, @RequestMapping("/api/videos"), inject VideoService, endpoints: GET, GET /{id}, GET /series/{seriesId})
- [ ] Run controller tests
- [ ] Commit VideoController

### Task 8: Create Highlight Controller
- [ ] Write test for HighlightController (test GET /api/highlights/video/{videoId})
- [ ] Implement HighlightController (@RestController, @RequestMapping("/api/highlights"), inject HighlightService, endpoints: GET /video/{videoId}, GET /{id})
- [ ] Run tests
- [ ] Commit HighlightController

### Task 9: Create Interaction Controller
- [ ] Write test for InteractionController (test POST /api/interactions creates interaction)
- [ ] Implement InteractionController (@RestController, @RequestMapping("/api/interactions"), inject InteractionService, endpoints: POST (createInteraction), GET /count/{highlightId})
- [ ] Run tests
- [ ] Commit InteractionController

### Task 10: Create Branch Controller
- [ ] Write test for BranchController (test GET /api/branches/video/{videoId})
- [ ] Implement BranchController (@RestController, @RequestMapping("/api/branches"), inject BranchService, endpoints: GET /video/{videoId}, GET /{id})
- [ ] Run tests
- [ ] Commit BranchController

### Task 11: Add CORS Configuration
- [ ] Create WebConfig class (implement WebFluxConfigurer, override addCorsMappings to allow Android client origin)
- [ ] Commit CORS configuration

---

## Phase 3: Android Client Foundation (Week 3-4)

### Task 12: Initialize Android Project
- [ ] Create Android project structure (app module, build.gradle.kts with dependencies: Compose, Hilt, Retrofit, OkHttp, kotlinx.serialization, Coroutines, ExoPlayer, Coil, Navigation)
- [ ] Configure AndroidManifest.xml (permissions: INTERNET, application tag with @HiltAndroidApp, allow cleartext traffic)
- [ ] Create DramaApplication class (@HiltAndroidApp)
- [ ] Create MainActivity (@AndroidEntryPoint, setContent with Compose theme)
- [ ] Initialize Git repository

### Task 13: Create Network Module (Hilt)
- [ ] Create Constants object (BASE_URL = "http://10.0.2.2:8080")
- [ ] Create NetworkModule (@Module, @InstallIn(SingletonComponent), provide: Json, OkHttpClient with logging interceptor, Retrofit with kotlinx.serialization converter, VideoApi, HighlightApi, InteractionApi, BranchApi)
- [ ] Commit network module

### Task 14: Create DTO Classes
- [ ] Create VideoDto (@Serializable with @SerialName annotations matching backend)
- [ ] Create HighlightDto (@Serializable)
- [ ] Create BranchDto and BranchOptionDto (@Serializable)
- [ ] Create InteractionDto (@Serializable)
- [ ] Commit DTOs

### Task 15: Create API Interfaces
- [ ] Create VideoApi interface (GET api/videos, GET api/videos/{id}, GET api/videos/series/{seriesId})
- [ ] Create HighlightApi interface (GET api/highlights/video/{videoId}, GET api/highlights/{id})
- [ ] Create InteractionApi interface (POST api/interactions, GET api/interactions/count/{highlightId})
- [ ] Create BranchApi interface (GET api/branches/video/{videoId}, GET api/branches/{id})
- [ ] Commit API interfaces

### Task 16: Create Domain Models
- [ ] Create Video data class (convert DTO fields, add helper methods)
- [ ] Create Highlight data class (parse config JSON field)
- [ ] Create Branch and BranchOption data classes
- [ ] Create Interaction data class
- [ ] Create Mapper extensions (VideoDto.toVideo(), HighlightDto.toHighlight(), etc.)
- [ ] Commit domain models

---

## Phase 4: Repository Layer (Week 4)

### Task 17: Create Repository Interfaces
- [ ] Create VideoRepository interface (interface methods: suspend fun getVideoList(): Result<List<Video>>, suspend fun getVideo(id: Long): Result<Video>)
- [ ] Create HighlightRepository interface (interface methods: suspend fun getHighlights(videoId: Long): Result<List<Highlight>>)
- [ ] Create InteractionRepository interface (interface methods: suspend fun createInteraction, suspend fun getInteractionCount)
- [ ] Create BranchRepository interface (interface methods: suspend fun getBranches(videoId: Long): Result<List<Branch>>)
- [ ] Commit repository interfaces

### Task 18: Implement Repository Layer
- [ ] Create VideoRepositoryImpl (@Inject constructor with VideoApi, implement getVideoList with try-catch returning Result.success/failure)
- [ ] Create HighlightRepositoryImpl (@Inject constructor with HighlightApi)
- [ ] Create InteractionRepositoryImpl (@Inject constructor with InteractionApi)
- [ ] Create BranchRepositoryImpl (@Inject constructor with BranchApi)
- [ ] Create RepositoryModule (@Module, @InstallIn(SingletonComponent), @Binds for each repository)
- [ ] Write unit tests for repositories (mock APIs, test success and error cases)
- [ ] Run tests
- [ ] Commit repository implementations

---

## Phase 5: UseCase Layer (Week 4)

### Task 19: Create UseCase Classes
- [ ] Create GetVideoListUseCase (@Inject constructor with VideoRepository, invoke(): Result<List<Video>>)
- [ ] Create GetVideoUseCase (inject VideoRepository, invoke(id): Result<Video>)
- [ ] Create GetHighlightsUseCase (inject HighlightRepository)
- [ ] Create CreateInteractionUseCase (inject InteractionRepository)
- [ ] Create GetBranchesUseCase (inject BranchRepository)
- [ ] Create UseCaseModule (@Module, @InstallIn(ViewModelComponent), @Binds for each use case)
- [ ] Commit UseCase layer

---

## Phase 6: ViewModels (Week 4-5)

### Task 20: Create VideoListViewModel
- [ ] Write test for VideoListViewModel (test loadVideos updates state)
- [ ] Create VideoListViewModel (@HiltViewModel, inject GetVideoListUseCase, create UiState data class, init block loads videos, expose StateFlow<UiState>)
- [ ] Run tests
- [ ] Commit VideoListViewModel

### Task 21: Create VideoPlayerViewModel
- [ ] Write test for VideoPlayerViewModel (test loadVideo, test highlight detection with timestamp)
- [ ] Create VideoPlayerViewModel (@HiltViewModel, inject GetVideoUseCase + GetHighlightsUseCase + GetBranchesUseCase, manage playback position, detect highlights at timestamp, detect branches)
- [ ] Run tests
- [ ] Commit VideoPlayerViewModel

### Task 22: Create InteractionViewModel
- [ ] Write test for InteractionViewModel (test createInteraction updates count)
- [ ] Create InteractionViewModel (@HiltViewModel, inject CreateInteractionUseCase, expose interaction count Flow)
- [ ] Run tests
- [ ] Commit InteractionViewModel

---

## Phase 7: UI Screens (Week 5-6)

### Task 23: Create VideoListScreen
- [ ] Create VideoListScreen composable (LazyColumn of VideoItem cards, display title/episode/thumbnail, click navigation to player)
- [ ] Create VideoItem composable (Card with Coil image, episode number badge, title text)
- [ ] Add loading and error states
- [ ] Commit VideoListScreen

### Task 24: Create VideoPlayerScreen
- [ ] Create VideoPlayerScreen composable (AndroidView for ExoPlayer, overlay for controls)
- [ ] Create PlayerControls composable (Play/Pause button, seekbar, current/total time display)
- [ ] Integrate ExoPlayer with video URL
- [ ] Implement player lifecycle (release in DisposableEffect)
- [ ] Commit VideoPlayerScreen

### Task 25: Create HighlightOverlay Component
- [ ] Create HighlightOverlay composable (AnimatedVisibility triggered by highlight state, display highlight title + interaction button)
- [ ] Create InteractionButton composable (Icon button with animation on click, call CreateInteractionUseCase)
- [ ] Create FloatingHeartAnimation composable (animate heart particles floating upward)
- [ ] Integrate HighlightOverlay into VideoPlayerScreen (trigger when current position matches highlight timestamp)
- [ ] Commit HighlightOverlay

### Task 26: Create BranchSelector Component
- [ ] Create BranchSelector composable (Dialog/BottomSheet with branch title and option buttons)
- [ ] Create BranchOptionButton composable (OutlinedButton with option text, onClick triggers branch selection)
- [ ] Add branch selection logic (pause video, show selector, resume after selection)
- [ ] Integrate BranchSelector into VideoPlayerScreen
- [ ] Commit BranchSelector

### Task 27: Create Navigation
- [ ] Create NavGraph (composable destinations: videoList, videoPlayer/{videoId})
- [ ] Create NavigationActions helper
- [ ] Update MainActivity to use NavHost
- [ ] Commit navigation

---

## Phase 8: ExoPlayer Integration (Week 5-6)

### Task 28: Implement ExoPlayer Manager
- [ ] Create ExoPlayerManager singleton class (manage single ExoPlayer instance, prepare media source, handle seek to position)
- [ ] Create PlayerListener (override onPlaybackStateChanged, onPositionDiscontinuity, onIsPlayingChanged)
- [ ] Implement periodic position callback (launch coroutine with delay(1000) to check current position)
- [ ] Add highlight detection logic (compare position with highlight timestamps, trigger callback)
- [ ] Add branch detection logic (compare position with branch timestamps, trigger callback)
- [ ] Commit ExoPlayerManager

### Task 29: Test Player Integration
- [ ] Write instrumented test for ExoPlayerManager (test play video, test seek, test position callback)
- [ ] Run tests on emulator
- [ ] Fix any issues
- [ ] Commit tests

---

## Phase 9: SSE Real-time Push (Week 6)

### Task 30: Backend SSE Implementation
- [ ] Add SSE endpoint to InteractionController (GET /api/interactions/stream/{videoId}, produces TEXT_EVENT_STREAM_VALUE)
- [ ] Create InteractionEventPublisher (Spring's SseEmitter, publish InteractionStats events)
- [ ] Update InteractionServiceImpl (inject EventPublisher, publish on createInteraction)
- [ ] Add Redis PubSub for distributed SSE (publish to channel "interactions:{videoId}", subscribe in controller)
- [ ] Test SSE endpoint with curl
- [ ] Commit SSE implementation

### Task 31: Android SSE Client
- [ ] Create InteractionSseClient class (inject OkHttpClient, connect method returns Flow<InteractionStats>)
- [ ] Use OkHttp EventSource.Builder with EventListener
- [ ] Parse SSE event data with kotlinx.serialization
- [ ] Handle connection errors and auto-reconnect
- [ ] Commit SSE client

### Task 32: Integrate SSE in ViewModel
- [ ] Update VideoPlayerViewModel (inject InteractionSseClient, collect flow in init block, update interaction stats state)
- [ ] Create InteractionStats composable (display like count, emoji counts, animate on updates)
- [ ] Test SSE streaming with real backend
- [ ] Commit SSE integration

---

## Phase 10: AI Content Generation (Week 6-7)

### Task 33: Backend AI Service
- [ ] Add Claude API dependency to pom.xml ( anthropic-java-sdk)
- [ ] Create AIContentService interface (method: generateBranchContent(prompt: String, context: String): Mono<GeneratedContent>)
- [ ] Create AIContentServiceImpl (inject Claude client, call messages API with prompt, parse response)
- [ ] Add @Async annotation for non-blocking generation
- [ ] Add fallback to preset content on API failure
- [ ] Write test for AI service (mock Claude client)
- [ ] Commit AI service

### Task 34: AI Content Endpoint
- [ ] Add POST /api/branches/generate endpoint to BranchController (accept GenerateContentRequest with prompt and context)
- [ ] Create GenerateContentRequest DTO (fields: prompt, context, branchId)
- [ ] Create GeneratedContentDto (fields: content, type: text/video)
- [ ] Commit AI endpoint

### Task 35: Android AI Generation UI
- [ ] Create BranchInputBottomSheet composable (TextField for custom prompt, "Generate" button with loading indicator)
- [ ] Update BranchSelector to show input option when branch type is "ai_generated" or "mixed"
- [ ] Create GenerateContentUseCase (inject BranchApi, call generate endpoint)
- [ ] Update VideoPlayerViewModel to handle content generation (show loading, display result)
- [ ] Create GeneratedContentView composable (display text content or play video from URL)
- [ ] Commit AI generation UI

---

## Phase 11: Testing & Polish (Week 7)

### Task 36: Backend Integration Tests
- [ ] Write integration test for video flow (create series, create video, get video list, get video by id)
- [ ] Write integration test for interaction flow (create highlight, create interaction, get count, stream SSE)
- [ ] Write integration test for branch flow (create branch with options, get branches by video)
- [ ] Run all integration tests
- [ ] Fix any failing tests
- [ ] Commit integration tests

### Task 37: Android UI Tests
- [ ] Write Compose UI test for VideoListScreen (assert video items displayed)
- [ ] Write Compose UI test for VideoPlayerScreen (assert player displayed, assert highlight overlay appears)
- [ ] Write Compose UI test for BranchSelector (assert options displayed, test click)
- [ ] Run UI tests
- [ ] Commit UI tests

### Task 38: Performance Optimization
- [ ] Add Redis caching for video list (5 min TTL)
- [ ] Add Redis caching for highlights (5 min TTL)
- [ ] Add Room database for offline video metadata on Android
- [ ] Add DataStore for user preferences and playback position
- [ ] Implement video preload in ExoPlayer
- [ ] Run performance tests
- [ ] Commit optimizations

### Task 39: Error Handling & UX Polish
- [ ] Add error handling in ViewModels (catch exceptions, show snackbar)
- [ ] Add loading indicators (CircularProgressIndicator in screens)
- [ ] Add empty states (when no videos, no highlights)
- [ ] Add retry buttons for failed network requests
- [ ] Polish animations (smooth transitions, enter/exit animations)
- [ ] Commit UX improvements

---

## Phase 12: Deployment (Week 7)

### Task 40: Tencent Cloud Setup
- [ ] Create Tencent Cloud account and Lighthouse server (2核4G, Ubuntu 22.04)
- [ ] Install JDK 17, MySQL 8.0, Redis on server
- [ ] Configure security group (open ports: 22, 80, 443, 8080)
- [ ] Create TencentDB MySQL instance (1核1G)
- [ ] Create COS bucket for video storage
- [ ] Upload sample videos to COS
- [ ] Document setup steps

### Task 41: Backend Deployment
- [ ] Create application-prod.yml (MySQL connection, Redis connection, Claude API key from env vars)
- [ ] Build backend JAR (mvn clean package -DskipTests)
- [ ] Upload JAR to server (scp or SFTP)
- [ ] Create systemd service file for Spring Boot app
- [ ] Start backend service (systemctl start drama-platform)
- [ ] Verify backend health (curl http://localhost:8080/actuator/health)
- [ ] Check logs (journalctl -u drama-platform -f)

### Task 42: Nginx Configuration
- [ ] Install Nginx on server
- [ ] Create Nginx config for drama-app.com (upstream to localhost:8080, proxy_set_header for real IP)
- [ ] Configure SSE support in Nginx (proxy_buffering off, proxy_cache off, proxy_read_timeout 86400s for /api/interactions/stream)
- [ ] Obtain SSL certificate (Let's Encrypt certbot)
- [ ] Configure HTTPS (redirect HTTP to HTTPS)
- [ ] Restart Nginx (systemctl restart nginx)
- [ ] Test HTTPS access (curl https://drama-app.com/api/videos)

### Task 43: Android Production Build
- [ ] Update BASE_URL in Constants to production domain (https://drama-app.com)
- [ ] Create signed APK (Build > Generate Signed Bundle/APK in Android Studio)
- [ ] Test APK on physical device (install via adb)
- [ ] Generate release APK or App Bundle (.aab)
- [ ] Document build process

### Task 44: Sample Data & Demo
- [ ] Create sample series data (title, description, cover image)
- [ ] Create sample episodes (3-5 videos, each with videoUrl pointing to COS)
- [ ] Create sample highlights (5-10 per video, with various types: conflict, reversal, sweet)
- [ ] Create sample branches (1-2 per video, with preset and ai_generated types)
- [ ] Insert sample data to production database (MySQL scripts)
- [ ] Test full flow: open app → see video list → play video → see highlight → interact → see branch → select branch
- [ ] Record demo video

---

## Phase 13: Documentation & Final Polish (Week 7)

### Task 45: Write README
- [ ] Create project README.md (architecture diagram, tech stack, features, setup instructions, deployment guide)
- [ ] Add API documentation (list all endpoints with request/response examples)
- [ ] Add screenshots (video list, player with highlight, branch selector)
- [ ] Add demo GIF or video link
- [ ] Commit README

### Task 46: Code Cleanup & Refactoring
- [ ] Run SonarQube or manual code review (check for code smells, unused imports, magic numbers)
- [ ] Add KDoc/Javadoc for public methods
- [ ] Refactor large files (>300 lines) into smaller focused classes
- [ ] Remove debug logs and commented code
- [ ] Run all tests one final time
- [ ] Commit cleanup

### Task 47: Final Testing
- [ ] Perform end-to-end testing (all user flows: browse, play, interact, branch)
- [ ] Test on different devices (various screen sizes, Android versions)
- [ ] Test network failures (airplane mode, slow network)
- [ ] Test concurrent users (2-3 users interacting simultaneously)
- [ ] Fix any bugs found
- [ ] Document known issues

### Task 48: Project Handoff
- [ ] Create Git tags for release versions (v1.0.0)
- [ ] Push final code to GitHub (push origin main --tags)
- [ ] Create GitHub Release with release notes and APK download link
- [ ] Submit project deliverables (GitHub link, demo video, documentation)

---

## Summary

**Total Tasks**: 48 tasks across 13 phases
**Estimated Timeline**: 7 weeks
**Key Milestones**:
- Week 1-2: Backend foundation complete (Tasks 1-11)
- Week 3-4: Android foundation + Repository/UseCase/ViewModel complete (Tasks 12-22)
- Week 5-6: UI + ExoPlayer + SSE complete (Tasks 23-32)
- Week 6-7: AI generation + Testing + Deployment complete (Tasks 33-48)

**Critical Path**:
1. Backend must be deployed before Android production build
2. Sample data must be ready for demo
3. SSE and AI features depend on backend completion

**Dependencies**:
- Backend Phase 1-2 → Android Phase 3 (need running backend)
- Android Phase 6-7 → Phase 8-9 (need ViewModels for player integration)
- Backend Phase 10 → Android Phase 10 (need AI endpoint)
- Backend Phase 11-12 → Final deployment

Each task follows TDD: Write test → Implement → Run test → Commit. All code has complete implementations with no placeholders.
