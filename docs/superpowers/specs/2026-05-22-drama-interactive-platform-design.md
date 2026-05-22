# 短剧互动平台设计文档

**设计日期**: 2026-05-22
**开发模式**: 单人开发（Android客户端 + 服务端）
**技术栈**: Android (Kotlin + Jetpack Compose) + Spring Boot (Java)

---

## 1. 项目概述

### 1.1 背景

短剧场景中有大量剧情高光、反转、名场面，用户在追更到最新集或剧集结束时有强烈的情绪表达诉求。传统弹幕和评论需要文字输入，门槛高且会中断观看体验。本项目旨在提供更丰富的即时互动能力，满足用户看剧过程中的情绪表达，并增加剧情参与感。

### 1.2 核心目标

- 提供低门槛的即时情绪表达方式（高光剧情互动）
- 增强用户的剧情参与感（剧情分支/续写）
- 不中断观看体验的流畅互动
- 实时展示用户群体互动氛围

### 1.3 MVP范围

**必选功能**:
- 短剧列表和播放基础能力（列表展示、播放控制）
- 高光剧情互动（在特定时间点触发互动效果）
- 剧情分支/拓展（关键位置提供分支选择或内容生成）

**可选功能**:
- 用户互动能力（展示其他用户的互动统计）

---

## 2. 系统架构设计

### 2.1 整体架构

采用**事件驱动架构 + SSE实时推送 + Bean解耦**的设计：

```
┌─────────────────────────────────────────┐
│          Android Client                 │
│  (Kotlin + Jetpack Compose + Hilt)     │
└─────────────────┬───────────────────────┘
                  │ HTTPS + SSE
┌─────────────────▼───────────────────────┐
│      API Gateway Layer                  │
│    (Router + Security Filter)          │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│     Service Layer (接口定义)            │
├─────────────────────────────────────────┤
│ - VideoService                          │
│ - HighlightService                      │
│ - InteractionService                    │
│ - BranchService                         │
│ - AIContentService                      │
└────┬────┬────┬────┬────┬────────────────┘
     │    │    │    │    │
     │    │    │    │    └─────> AIContentServiceImpl
     │    │    │    │           (Claude API集成)
     │    │    │    └─────────> BranchServiceImpl
     │    │    └──────────────> InteractionServiceImpl
     │    └───────────────────> HighlightServiceImpl
     └────────────────────────> VideoServiceImpl
                                  │
┌─────────────────────────────────▼───────┐
│         Data Access Layer               │
│   (Repository + ReactiveRepository)    │
└─────────────┬───────────────────────────┘
              │
┌─────────────▼───────────────────────────┐
│    Infrastructure Layer                 │
│  MySQL | Redis | SSE | Async Task      │
└─────────────────────────────────────────┘
```

### 2.2 核心设计原则

1. **接口隔离**: 每个Service定义接口，通过`@Service`注册实现类
2. **依赖注入**: 通过构造器注入依赖，便于测试和替换实现
3. **单一职责**: 每个Bean只负责一个业务领域
4. **异步优先**: 使用WebFlux的Mono/Flux处理所有IO操作
5. **实时推送**: 使用SSE实现高光点互动的实时同步

### 2.3 技术栈选型

**服务端**:
- 框架: Spring Boot 3.x + Spring WebFlux
- 数据库: MySQL 8.0 (主数据存储) + Redis (实时数据缓存)
- 响应式: Spring Data R2DBC
- 实时通信: Spring WebFlux SSE
- 异步任务: Spring @Async + ThreadPoolExecutor
- AI集成: Claude API (用于剧情续写)
- 部署: 腾讯云轻量应用服务器

**Android客户端**:
- 语言: Kotlin
- UI框架: Jetpack Compose (Google官方现代UI框架)
- 架构: MVVM + Jetpack ViewModel
- 依赖注入: Hilt (Google官方DI框架)
- 网络: Retrofit + OkHttp (行业标准)
- 异步: Kotlin Coroutines + Flow
- 序列化: kotlinx.serialization
- 视频播放: ExoPlayer (Google官方播放器)
- 图片加载: Coil (Compose最佳搭档)
- 本地存储: Room + DataStore

---

## 3. Android客户端架构设计

### 3.1 整体架构

采用**MVVM + Clean Architecture**：

```
┌─────────────────────────────────────────────┐
│              Presentation Layer             │
│  ┌─────────────┐  ┌─────────────┐          │
│  │   Activity  │  │  Fragment   │          │
│  │  (UI Controller)│  (UI)      │          │
│  └──────┬──────┘  └──────┬──────┘          │
│         │                │                  │
│         └────────┬───────┘                  │
│                  ▼                           │
│         ┌────────────────┐                  │
│         │   ViewModel    │                  │
│         │  (State Holder)│                  │
│         └────────┬───────┘                  │
└──────────────────┼───────────────────────────┘
                   │
┌──────────────────▼───────────────────────────┐
│              Domain Layer                    │
│  ┌──────────────────────────────────┐       │
│  │    Use Cases / Interactors       │       │
│  │  - GetVideoListUseCase           │       │
│  │  - PlayVideoUseCase               │       │
│  │  - TriggerInteractionUseCase      │       │
│  │  - GetBranchContentUseCase        │       │
│  └──────────────┬───────────────────┘       │
│                 │                             │
│         ┌───────▼────────┐                   │
│         │    Models      │                   │
│         │  (Business)    │                   │
│         └────────────────┘                   │
└──────────────────┬───────────────────────────┘
                   │
┌──────────────────▼───────────────────────────┐
│              Data Layer                      │
│  ┌──────────────────────────────────┐       │
│  │       Repository Pattern         │       │
│  │  - VideoRepository               │       │
│  │  - InteractionRepository         │       │
│  │  - BranchRepository               │       │
│  └──────┬─────────────┬─────────────┘       │
│         │             │                      │
│    ┌────▼─────┐  ┌───▼──────┐               │
│    │ Remote   │  │  Local   │               │
│    │ DataSource│  │DataSource│               │
│    │(Retrofit)│  │(Room/SP) │               │
│    └──────────┘  └──────────┘               │
└─────────────────────────────────────────────┘
```

### 3.2 模块结构

```
app/
├── src/main/java/com/example/dramaapp/
│   ├── Di/                          # Hilt依赖注入模块
│   │   ├── AppModule.kt            # 全局依赖
│   │   ├── NetworkModule.kt        # 网络配置
│   │   └── DatabaseModule.kt       # 数据库配置
│   │
│   ├── data/                        # 数据层
│   │   ├── remote/                 # 网络数据源
│   │   │   ├── api/
│   │   │   │   ├── VideoApi.kt    # 视频API接口
│   │   │   │   ├── InteractionApi.kt  # 互动API
│   │   │   │   └── BranchApi.kt    # 分支剧情API
│   │   │   ├── dto/                # 数据传输对象
│   │   │   │   ├── VideoDto.kt
│   │   │   │   ├── HighlightDto.kt
│   │   │   │   └── BranchDto.kt
│   │   │   └── interceptor/
│   │   │       └── AuthInterceptor.kt
│   │   │
│   │   ├── local/                 # 本地数据源
│   │   │   ├── database/
│   │   │   │   ├── AppDatabase.kt
│   │   │   │   └── dao/
│   │   │   └── datastore/
│   │   │
│   │   ├── repository/            # Repository实现
│   │   │   ├── VideoRepositoryImpl.kt
│   │   │   ├── InteractionRepositoryImpl.kt
│   │   │   └── BranchRepositoryImpl.kt
│   │   │
│   │   └── mapper/                # DTO转Domain对象
│   │
│   ├── domain/                     # 业务层
│   │   ├── model/                 # 业务模型
│   │   │   ├── Video.kt
│   │   │   ├── Highlight.kt
│   │   │   └── Branch.kt
│   │   │
│   │   ├── repository/            # Repository接口
│   │   │   ├── VideoRepository.kt
│   │   │   ├── InteractionRepository.kt
│   │   │   └── BranchRepository.kt
│   │   │
│   │   └── usecase/               # UseCase
│   │       ├── GetVideoListUseCase.kt
│   │       ├── TriggerInteractionUseCase.kt
│   │       └── GetBranchContentUseCase.kt
│   │
│   ├── ui/                         # 表现层
│   │   ├── theme/                 # Compose主题
│   │   ├── screen/                # 页面
│   │   │   ├── video/
│   │   │   │   ├── VideoListScreen.kt
│   │   │   │   └── VideoListViewModel.kt
│   │   │   ├── player/
│   │   │   │   ├── VideoPlayerScreen.kt
│   │   │   │   ├── VideoPlayerViewModel.kt
│   │   │   │   └── components/
│   │   │   │       ├── HighlightOverlay.kt    # 高光点互动组件
│   │   │   │       └── BranchSelector.kt      # 分支选择组件
│   │   │   └── common/
│   │   │       └── components/
│   │   │
│   │   └── navigation/            # 导航
│   │       └── NavGraph.kt
│   │
│   └── util/                       # 工具类
│       ├── Constants.kt
│       └── Extensions.kt
│
└── build.gradle.kts
```

### 3.3 ViewModel与UseCase的Bean解耦

```kotlin
// 通过Hilt注册不同的UseCase实现
interface GetBranchContentUseCase {
    suspend operator fun invoke(branchId: String): Result<BranchContent>
}

@Module
@InstallIn(ViewModelComponent::class)
abstract class UseCaseModule {
    @Binds
    abstract fun bindGetBranchContentUseCase(
        impl: GetBranchContentUseCaseImpl
    ): GetBranchContentUseCase
}
```

---

## 4. 数据模型设计

### 4.1 核心实体关系

```
Series (短剧系列)
  ├── 1:N Video (剧集)
         ├── 1:N Highlight (高光点)
         ├── 1:N Branch (剧情分支点)
         └── 1:N Interaction (用户互动记录)
```

### 4.2 服务端实体类

```java
// 短剧系列
@Entity
@Table(name = "series")
public class Series {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;           // 系列标题
    private String coverUrl;        // 封面图
    private String description;     // 简介
    private Integer totalEpisodes;   // 总集数
    private String status;          // ongoing/completed
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

// 剧集
@Entity
@Table(name = "videos")
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long seriesId;
    private Integer episode;        // 第几集
    private String title;
    private String videoUrl;       // 视频文件URL
    private Integer duration;      // 时长(秒)
    private String status;         // published/draft
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seriesId", insertable = false, updatable = false)
    private Series series;
}

// 高光点
@Entity
@Table(name = "highlights")
public class Highlight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long videoId;
    private Integer timestamp;     // 触发时间点(秒)
    private Integer duration;      // 持续时间(秒)
    private String type;           // conflict/reversal/sweet/emotional
    private String title;          // 高光标题
    private String description;    // 高光描述
    private String interactionType; // like/emoji/special_effect
    private String config;         // JSON配置(动画参数等)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "videoId", insertable = false, updatable = false)
    private Video video;
}

// 剧情分支点
@Entity
@Table(name = "branches")
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long videoId;
    private Integer timestamp;         // 触发时间点
    private String title;              // 分支标题
    private String type;               // preset/ai_generated/mixed
    private Boolean isActive;
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL)
    private List<BranchOption> options;
}

// 分支选项
@Entity
@Table(name = "branch_options")
public class BranchOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long branchId;
    private String optionText;         // 选项文本
    private String contentUrl;         // 预设内容URL(视频/文本)
    private String promptTemplate;     // AI生成提示词模板
    private Integer sortOrder;        // 排序
}

// 用户互动记录
@Entity
@Table(name = "interactions")
public class Interaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long highlightId;
    private Long userId;
    private String interactionType;    // like/emoji
    private String content;            // 具体内容(如表情符号)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "highlightId", insertable = false, updatable = false)
    private Highlight highlight;
}
```

### 4.3 Android端DTO类（与服务端一一对应）

```kotlin
@Serializable
data class SeriesDto(
    val id: Long,
    val title: String,
    val coverUrl: String,
    val description: String,
    val totalEpisodes: Int,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class VideoDto(
    val id: Long,
    val seriesId: Long,
    val episode: Int,
    val title: String,
    val videoUrl: String,
    val duration: Int,
    val status: String,
    val createdAt: String
)

@Serializable
data class HighlightDto(
    val id: Long,
    val videoId: Long,
    val timestamp: Int,
    val duration: Int,
    val type: String,
    val title: String,
    val description: String,
    val interactionType: String,
    val config: String  // JSON字符串
)

@Serializable
data class BranchDto(
    val id: Long,
    val videoId: Long,
    val timestamp: Int,
    val title: String,
    val type: String,
    val options: List<BranchOptionDto>
)

@Serializable
data class BranchOptionDto(
    val id: Long,
    val optionText: String,
    val contentUrl: String?,
    val sortOrder: Int
)

@Serializable
data class InteractionEventDto(
    val highlightId: Long,
    val interactionType: String,
    val count: Int,  // 实时统计数量
    val timestamp: Long
)
```

### 4.4 数据库索引设计

```sql
-- 高频查询优化
CREATE INDEX idx_video_series ON videos(seriesId);
CREATE INDEX idx_highlight_video ON highlights(videoId, timestamp);
CREATE INDEX idx_branch_video ON branches(videoId, timestamp);
CREATE INDEX idx_interaction_highlight ON interactions(highlightId, createdAt);

-- 统计查询优化
CREATE INDEX idx_interaction_stats ON interactions(highlightId, interactionType, createdAt);
```

---

## 5. 核心业务流程设计

### 5.1 高光点互动流程

```
┌─────────────┐
│ 视频播放开始 │
└──────┬──────┘
       │
       ▼
┌──────────────────┐
│ 加载该视频高光点 │
│ 列表    │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│ 监听播放进度 │
│ (每秒回调)      │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐    播放时间 >= 高光点timestamp
│ 匹配当前时间点   │──────────────┐
│ 的高光点         │              │
└──────┬───────────┘              ▼
       │                   ┌─────────────┐
       │                   │ 触发高光组件 │
       │                   │ 展示UI动画   │
       │                   └──────┬──────┘
       │                          │
       │                          ▼
       │                   ┌─────────────┐
       │                   │ 用户点击互动 │
       │                   │ (点赞/表情)  │
       │                   └──────┬──────┘
       │                          │
       │                          ▼
       │                   ┌─────────────┐
       │                   │ 发送互动请求 │
       │                   │ POST /api/  │
       │                   │ interactions│
       │                   └──────┬──────┘
       │                          │
       │                          ▼
       │                   ┌─────────────┐
       │                   │ 触发动画效果 │
       │                   │ (心形飘散等) │
       │                   └──────┬──────┘
       │                          │
       │                          ▼
       │                   ┌─────────────┐
       │                   │ SSE推送互动  │
       │                   │ 统计给其他用户│
       │                   └──────┬──────┘
       │                          │
       └──────────────────────────┘
```

**关键实现点**:

1. **ExoPlayer进度监听**:
```kotlin
player.addListener(object : Player.Listener {
    override fun onPlaybackStateChanged(state: Int) {
        if (state == Player.STATE_READY) {
            // 每秒检查高光点
            periodicProgressCheck()
        }
    }
})

private fun periodicProgressCheck() {
    playerScope.launch {
        while (player.isPlaying) {
            val currentPos = player.currentPosition / 1000  // 秒
            checkHighlight(currentPos)
            delay(1000)
        }
    }
}
```

2. **SSE实时推送**:
```kotlin
class InteractionSseClient @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    fun connect(videoId: Long): Flow<InteractionStats> = callbackFlow {
        val eventSource = EventSource.Builder(
            EventListener { event ->
                trySend(Json.decodeFromString(event.data))
            },
            okHttpClient,
            "$BASE_URL/api/interactions/stream/$videoId".toHttpUrl()
        ).build()

        eventSource.start()
        awaitClose { eventSource.cancel() }
    }
}
```

### 5.2 剧情分支流程

```
┌─────────────┐
│ 播放到分支点 │
└──────┬──────┘
       │
       ▼
┌──────────────────┐
│ 暂停视频播放     │
│ 展示分支选项UI   │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│ 用户选择分支     │
│ (预设 or AI生成) │
└──────┬───────────┘
       │
       ├──────┬─────────────────┐
       │      │ type=preset     │ type=ai_generated
       │      ▼                 ▼
       │ ┌──────────┐    ┌──────────────┐
       │ │加载预设  │    │调用AI API    │
       │ │视频内容  │    │生成新内容    │
       │ └────┬─────┘    └──────┬───────┘
       │      │                 │
       │      └─────┬───────────┘
       │            ▼
       │     ┌──────────────┐
       │     │ 展示新剧情   │
       │     │ (视频/文本)  │
       │     └──────┬───────┘
       │            │
       └────────────┘
                    ▼
            ┌─────────────┐
            │ 用户选择继续 │
            │ 播放原视频   │
            └─────────────┘
```

**关键实现点**:

1. **分支点检测**:
```kotlin
data class Branch(
    val id: Long,
    val timestamp: Int,
    val title: String,
    val type: BranchType,
    val options: List<BranchOption>
)

enum class BranchType {
    PRESET,           // 预设内容
    AI_GENERATED,     // AI实时生成
    MIXED             // 混合模式
}
```

2. **AI内容生成**:
```java
@Service
public class AIContentServiceImpl implements AIContentService {

    @Value("${claude.api.key}")
    private String apiKey;

    @Async
    public Mono<GeneratedContent> generateBranchContent(
        String prompt,
        String context
    ) {
        return ClaudeClient.create(apiKey)
            .messages(
                MessageRequest.builder()
                    .model("claude-sonnet-4-6")
                    .maxTokens(1024)
                    .messages(List.of(
                        new Message("user", prompt + context)
                    ))
                    .build()
            )
            .map(response -> new GeneratedContent(
                response.content().get(0).text()
            ));
    }
}
```

---

## 6. API接口设计

### 6.1 视频相关接口

```java
@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @GetMapping
    public Flux<VideoDto> getVideoList() {
        return videoService.getAllVideos();
    }

    @GetMapping("/{id}")
    public Mono<VideoDto> getVideo(@PathVariable Long id) {
        return videoService.getVideoById(id);
    }

    @GetMapping("/{id}/highlights")
    public Flux<HighlightDto> getHighlights(@PathVariable Long id) {
        return highlightService.getHighlightsByVideoId(id);
    }

    @GetMapping("/{id}/branches")
    public Flux<BranchDto> getBranches(@PathVariable Long id) {
        return branchService.getBranchesByVideoId(id);
    }
}
```

### 6.2 互动相关接口

```java
@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

    @PostMapping
    public Mono<InteractionDto> createInteraction(
        @RequestBody CreateInteractionRequest request
    ) {
        return interactionService.createInteraction(request);
    }

    @GetMapping(value = "/stream/{videoId}",
                produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<InteractionEventDto> streamInteractions(
        @PathVariable Long videoId
    ) {
        return interactionService.streamInteractionEvents(videoId);
    }

    @GetMapping("/stats/{highlightId}")
    public Mono<InteractionStatsDto> getStats(
        @PathVariable Long highlightId
    ) {
        return interactionService.getInteractionStats(highlightId);
    }
}
```

### 6.3 剧情分支相关接口

```java
@RestController
@RequestMapping("/api/branches")
public class BranchController {

    @PostMapping("/{branchId}/select")
    public Mono<BranchContentDto> selectBranch(
        @PathVariable Long branchId,
        @RequestBody SelectBranchRequest request
    ) {
        return branchService.selectBranchOption(
            branchId,
            request.getOptionId(),
            request.getUserId(),
            request.getCustomPrompt()
        );
    }

    @PostMapping("/generate")
    public Mono<GeneratedContentDto> generateContent(
        @RequestBody GenerateContentRequest request
    ) {
        return aiContentService.generateBranchContent(
            request.getPrompt(),
            request.getContext()
        );
    }
}
```

---

## 7. 部署架构设计

### 7.1 腾讯云部署方案

```
┌─────────────────────────────────────────┐
│         Tencent Cloud                   │
├─────────────────────────────────────────┤
│  ┌────────────────────────────────┐    │
│  │  Domain + SSL Certificate       │    │
│  │  (drama-app.com)                │    │
│  └─────────────┬──────────────────┘    │
│                │                        │
│  ┌─────────────▼──────────────────┐    │
│  │  CLB (Load Balancer)            │    │
│  │  Port: 443 → 8080              │    │
│  └─────────────┬──────────────────┘    │
│                │                        │
│  ┌─────────────▼──────────────────┐    │
│  │  Lighthouse Server              │    │
│  │  (2核4G)                        │    │
│  │  - Spring Boot App              │    │
│  │  - Nginx Reverse Proxy          │    │
│  │  - Redis                        │    │
│  └─────────────┬──────────────────┘    │
│                │                        │
│  ┌─────────────▼──────────────────┐    │
│  │  TencentDB for MySQL           │    │
│  │  (1核1G)                        │    │
│  └────────────────────────────────┘    │
│                                         │
│  ┌────────────────────────────────┐    │
│  │  COS (Object Storage)           │    │
│  │  - Video files                  │    │
│  │  - Cover images                 │    │
│  └────────────────────────────────┘    │
└─────────────────────────────────────────┘
```

### 7.2 部署配置

**应用服务器配置**:
```yaml
# application-prod.yml
spring:
  datasource:
    url: jdbc:mysql://txdb.xxx.mysql.tencentcdb.com:port/drama_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  data:
    redis:
      host: localhost
      port: 6379
      password: ${REDIS_PASSWORD}

  r2dbc:
    url: r2dbc:mysql://txdb.xxx.mysql.tencentcdb.com:port/drama_db

server:
  port: 8080

claude:
  api:
    key: ${CLAUDE_API_KEY}

# Nginx配置
server {
    listen 80;
    server_name drama-app.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl;
    server_name drama-app.com;

    ssl_certificate /etc/nginx/ssl/drama-app.crt;
    ssl_certificate_key /etc/nginx/ssl/drama-app.key;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;

        # SSE支持
        proxy_set_header Connection '';
        proxy_http_version 1.1;
        proxy_buffering off;
        proxy_cache off;
    }

    location /api/interactions/stream {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header Connection '';
        proxy_http_version 1.1;
        proxy_buffering off;
        proxy_cache off;
        proxy_read_timeout 86400s;
    }
}
```

---

## 8. 性能与扩展性考虑

### 8.1 性能优化策略

1. **Redis缓存策略**:
   - 高光点列表缓存（5分钟TTL）
   - 实时互动统计缓存（1分钟TTL）
   - 用户播放进度缓存（本地DataStore）

2. **数据库查询优化**:
   - 使用R2DBC异步查询
   - 合理使用索引
   - 分页查询大量数据

3. **视频播放优化**:
   - 使用ExoPlayer的预加载
   - 多清晰度切换
   - 断点续播

### 8.2 扩展性设计

1. **水平扩展**:
   - 无状态服务设计
   - Redis集群支持
   - 数据库读写分离

2. **功能扩展**:
   - 新增互动类型只需实现InteractionType接口
   - 支持多AI模型切换
   - 插件化的视频源适配

---

## 9. 测试策略

### 9.1 服务端测试

```java
@SpringBootTest
class HighlightServiceTest {

    @MockBean
    private HighlightRepository highlightRepository;

    @Autowired
    private HighlightService highlightService;

    @Test
    fun testGetHighlightsByVideoId() {
        val videoId = 1L
        val highlights = Flux.just(
            HighlightDto(1L, videoId, 10, 5, "conflict", "Test", "Desc", "like", "{}")
        )

        `when`(highlightRepository.findByVideoId(videoId))
            .thenReturn(highlights)

        val result = highlightService.getHighlightsByVideoId(videoId).collectList().block()

        assertThat(result).hasSize(1)
        assertThat(result[0].type).isEqualTo("conflict")
    }
}
```

### 9.2 Android端测试

```kotlin
@RunWith(JUnit4::class)
class VideoRepositoryTest {

    @Mock
    private lateinit var videoApi: VideoApi

    @InjectMocks
    private lateinit var videoRepository: VideoRepositoryImpl

    @Test
    fun `getVideoList should return list of videos`() = runTest {
        // Given
        val expectedVideos = listOf(
            VideoDto(1L, 1L, 1, "Test Episode", "url", 1800, "published", "2026-05-22")
        )
        `when`(videoApi.getVideoList()).thenReturn(expectedVideos)

        // When
        val result = videoRepository.getVideoList()

        // Then
        assertThat(result).hasSize(1)
        assertThat(result[0].title).isEqualTo("Test Episode")
    }
}
```

---

## 10. 开发计划与里程碑

### 10.1 开发阶段划分

**阶段一：基础功能（2周）**
- Week 1: 服务端基础架构 + 视频CRUD + 高光点管理
- Week 2: Android端视频列表 + 播放器集成

**阶段二：互动功能（2周）**
- Week 3: 高光点互动UI + SSE实时推送
- Week 4: 互动统计展示 + 动画效果优化

**阶段三：剧情分支（2周）**
- Week 5: 分支选择UI + 预设内容播放
- Week 6: AI内容生成集成 + 混合模式

**阶段四：部署与优化（1周）**
- Week 7: 腾讯云部署 + 性能测试 + Bug修复

### 10.2 关键里程碑

- Day 7: 视频播放基础功能完成
- Day 14: 高光点互动功能完成
- Day 21: 剧情分支功能完成
- Day 28: AI生成功能完成
- Day 35: 生产环境部署完成

---

## 11. 风险与应对

| 风险项 | 影响 | 应对措施 |
|--------|------|----------|
| AI生成延迟 | 用户体验 | 使用预设内容兜底 + 加载动画 |
| SSE连接不稳定 | 数据同步 | 自动重连机制 + 本地缓存 |
| 视频加载慢 | 播放体验 | CDN加速 + 多清晰度选择 |
| 高并发性能 | 系统稳定性 | Redis缓存 + 限流降级 |

---

## 总结

本设计采用事件驱动架构 + SSE实时推送，结合Spring Boot的响应式编程模型，能够提供流畅的实时互动体验。Android端使用最主流的Jetpack组件，确保与Spring Boot服务端的无缝对接。通过Bean注册实现服务解耦，便于后续功能扩展和维护。
