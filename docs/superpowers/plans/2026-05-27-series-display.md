# 短剧分类展示功能实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将Android客户端的视频展示从平铺列表改造为按短剧分类展示，添加视频详情页，并实现封面自动生成功能

**Architecture:** 四层导航结构 (HomeScreen → SeriesDetailScreen → VideoDetailScreen → FullPlayerScreen)，后端使用Spring Boot提供短剧列表和封面管理API，使用JavaCV从视频第1集抽取帧作为封面

**Tech Stack:** Spring Boot, JPA, MySQL, MinIO, JavaCV, Jetpack Compose, ExoPlayer, Coil, Hilt, Kotlinx Serialization

---

## 文件结构

### 后端文件 (Backend)

**新增:**
- `backend/src/main/java/com/drama/service/CoverGenerationService.java` - 视频帧提取和封面生成服务
- `backend/src/main/java/com/drama/controller/AdminController.java` (修改) - 添加封面生成管理接口

**修改:**
- `backend/src/main/java/com/drama/controller/SeriesController.java` - 添加获取短剧集数列表和封面上传接口
- `backend/src/main/java/com/drama/repository/VideoRepository.java` - 添加按seriesId查询方法(已存在)

### Android文件

**新增:**
- `android/app/src/main/java/com/example/dramaapp/data/remote/dto/SeriesDto.kt` - 短剧数据传输对象
- `android/app/src/main/java/com/example/dramaapp/data/remote/api/SeriesApi.kt` - 短剧API接口
- `android/app/src/main/java/com/example/dramaapp/data/repository/SeriesRepository.kt` - 短剧数据仓库
- `android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesListUseCase.kt` - 获取短剧列表用例
- `android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesVideosUseCase.kt` - 获取短剧集数用例
- `android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailScreen.kt` - 短剧详情页UI
- `android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailViewModel.kt` - 短剧详情页ViewModel
- `android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailScreen.kt` - 视频详情页UI
- `android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailViewModel.kt` - 视频详情页ViewModel
- `android/app/src/main/java/com/example/dramaapp/ui/components/SeriesCard.kt` - 短剧卡片组件

**修改:**
- `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeScreen.kt` - 改为显示短剧网格而非视频列表
- `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeViewModel.kt` - 改为加载短剧数据
- `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavigationActions.kt` - 添加新屏幕导航路由
- `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt` - 添加新屏幕导航图

---

## Task 1: 后端 - 添加短剧集数列表API

**Files:**
- Modify: `backend/src/main/java/com/drama/controller/SeriesController.java`

- [ ] **Step 1: 添加获取短剧集数列表的API接口**

在 `SeriesController.java` 中添加新方法:

```java
/**
 * 获取某部短剧的所有集数
 */
@GetMapping("/{id}/videos")
public ResponseEntity<List<Video>> getSeriesVideos(@PathVariable Long id) {
    List<Video> videos = videoRepository.findBySeriesId(id);
    return ResponseEntity.ok(videos);
}
```

在类的构造函数中注入 `VideoRepository`:

```java
private final SeriesRepository seriesRepository;
private final VideoRepository videoRepository;

public SeriesController(SeriesRepository seriesRepository, VideoRepository videoRepository) {
    this.seriesRepository = seriesRepository;
    this.videoRepository = videoRepository;
}
```

添加导入:

```java
import com.drama.entity.Video;
import com.drama.repository.VideoRepository;
```

- [ ] **Step 2: 测试API接口**

启动Spring Boot应用:

```bash
cd backend
./mvnw spring-boot:run
```

使用curl测试:

```bash
curl http://localhost:8080/api/series/1/videos
```

预期输出: JSON数组包含该短剧的所有集数信息

- [ ] **Step 3: 提交代码**

```bash
git add backend/src/main/java/com/drama/controller/SeriesController.java
git commit -m "feat: 添加获取短剧集数列表API"
```

---

## Task 2: 后端 - 添加封面上传接口

**Files:**
- Modify: `backend/src/main/java/com/drama/controller/SeriesController.java`

- [ ] **Step 1: 添加封面上传接口**

在 `SeriesController.java` 中添加新方法:

```java
/**
 * 上传/更换短剧封面
 */
@PostMapping("/{id}/cover")
public ResponseEntity<Map<String, Object>> uploadCover(
        @PathVariable Long id,
        @RequestParam("file") MultipartFile file) {

    try {
        // 验证短剧是否存在
        Series series = seriesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("短剧不存在"));

        // 上传封面到MinIO
        String coverUrl = minioService.uploadFile(
                file.getInputStream(),
                file.getSize(),
                file.getContentType(),
                "covers/series_" + id + ".jpg"
        );

        // 更新数据库
        series.setCoverUrl(coverUrl);
        seriesRepository.save(series);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "封面上传成功");
        response.put("coverUrl", coverUrl);

        return ResponseEntity.ok(response);
    } catch (Exception e) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "封面上传失败: " + e.getMessage());
        return ResponseEntity.status(500).body(response);
    }
}
```

注入 `MinioService`:

```java
private final MinioService minioService;

public SeriesController(SeriesRepository seriesRepository, VideoRepository videoRepository, MinioService minioService) {
    this.seriesRepository = seriesRepository;
    this.videoRepository = videoRepository;
    this.minioService = minioService;
}
```

添加导入:

```java
import com.drama.service.MinioService;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import java.util.HashMap;
```

- [ ] **Step 2: 测试封面上传接口**

启动应用并测试上传:

```bash
curl -X POST http://localhost:8080/api/series/1/cover \
  -F "file=@/path/to/cover.jpg"
```

预期输出: JSON包含成功标志和封面URL

- [ ] **Step 3: 提交代码**

```bash
git add backend/src/main/java/com/drama/controller/SeriesController.java
git commit -m "feat: 添加短剧封面上传接口"
```

---

## Task 3: 后端 - 实现视频帧提取和封面生成服务

**Files:**
- Create: `backend/src/main/java/com/drama/service/CoverGenerationService.java`
- Modify: `backend/pom.xml`

- [ ] **Step 1: 添加JavaCV依赖**

在 `backend/pom.xml` 的 `<dependencies>` 标签内添加:

```xml
<!-- JavaCV for video frame extraction -->
<dependency>
    <groupId>org.bytedeco</groupId>
    <artifactId>javacv-platform</artifactId>
    <version>1.5.9</version>
</dependency>
```

- [ ] **Step 2: 创建封面生成服务**

创建文件 `backend/src/main/java/com/drama/service/CoverGenerationService.java`:

```java
package com.drama.service;

import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

@Service
public class CoverGenerationService {

    @Autowired
    private SeriesRepository seriesRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private MinioService minioService;

    /**
     * 为所有缺少封面的短剧生成封面
     */
    public int generateMissingCovers() {
        List<Series> seriesWithoutCovers = seriesRepository.findAll()
                .stream()
                .filter(s -> s.getCoverUrl() == null || s.getCoverUrl().isEmpty())
                .toList();

        int generated = 0;
        for (Series series : seriesWithoutCovers) {
            try {
                if (generateCoverForSeries(series.getId())) {
                    generated++;
                }
            } catch (Exception e) {
                System.err.println("生成封面失败 for series " + series.getId() + ": " + e.getMessage());
            }
        }

        return generated;
    }

    /**
     * 为指定短剧生成封面
     */
    public boolean generateCoverForSeries(Long seriesId) throws Exception {
        // 查找第1集
        List<Video> videos = videoRepository.findBySeriesId(seriesId);
        Video firstEpisode = videos.stream()
                .filter(v -> v.getEpisode() != null && v.getEpisode() == 1)
                .findFirst()
                .orElse(null);

        if (firstEpisode == null || firstEpisode.getVideoUrl() == null) {
            return false;
        }

        // 从视频URL提取帧
        String coverUrl = extractFrameAndUpload(firstEpisode.getVideoUrl(), seriesId);

        // 更新数据库
        Series series = seriesRepository.findById(seriesId).orElse(null);
        if (series != null) {
            series.setCoverUrl(coverUrl);
            seriesRepository.save(series);
        }

        return true;
    }

    /**
     * 从视频中提取帧并上传到MinIO
     */
    private String extractFrameAndUpload(String videoUrl, Long seriesId) throws Exception {
        FFmpegFrameGrabber grabber = null;
        Java2DFrameConverter converter = null;

        try {
            grabber = new FFmpegFrameGrabber(videoUrl);
            grabber.start();

            // 跳转到第5秒
            int targetSecond = 5;
            double frameRate = grabber.getFrameRate();
            int targetFrame = (int) (targetSecond * frameRate);

            if (targetFrame > grabber.getLengthInFrames()) {
                targetFrame = 1; // 如果视频短于5秒,取第一帧
            }

            grabber.setFrameNumber(targetFrame);

            // 提取帧
            converter = new Java2DFrameConverter();
            BufferedImage frame = converter.convert(grabber.grab());

            if (frame == null) {
                throw new RuntimeException("无法提取视频帧");
            }

            // 缩放到标准封面尺寸 (480x720)
            BufferedImage scaledFrame = scaleImage(frame, 480, 720);

            // 转换为输入流
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(scaledFrame, "jpg", baos);
            InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());

            // 上传到MinIO
            String coverPath = "covers/series_" + seriesId + ".jpg";
            return minioService.uploadFile(inputStream, baos.size(), "image/jpeg", coverPath);

        } finally {
            if (converter != null) {
                converter.close();
            }
            if (grabber != null) {
                grabber.close();
            }
        }
    }

    /**
     * 缩放图片到指定尺寸
     */
    private BufferedImage scaleImage(BufferedImage original, int width, int height) {
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D graphics = scaled.createGraphics();
        graphics.drawImage(original, 0, 0, width, height, null);
        graphics.dispose();
        return scaled;
    }
}
```

- [ ] **Step 3: 添加管理员接口调用封面生成**

修改 `backend/src/main/java/com/drama/controller/AdminController.java`,添加方法:

```java
@Autowired
private CoverGenerationService coverGenerationService;

/**
 * 管理员接口: 自动生成所有缺失的封面
 */
@PostMapping("/api/admin/generate-covers")
public ResponseEntity<Map<String, Object>> generateCovers() {
    try {
        int generated = coverGenerationService.generateMissingCovers();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "封面生成完成");
        response.put("generated", generated);

        return ResponseEntity.ok(response);
    } catch (Exception e) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "封面生成失败: " + e.getMessage());
        return ResponseEntity.status(500).body(response);
    }
}
```

添加必要的导入:

```java
import com.drama.service.CoverGenerationService;
import java.util.Map;
import java.util.HashMap;
```

- [ ] **Step 4: 测试封面生成功能**

启动应用并调用接口:

```bash
curl -X POST http://localhost:8080/api/admin/generate-covers
```

预期输出: JSON显示生成的封面数量

- [ ] **Step 5: 提交代码**

```bash
git add backend/pom.xml backend/src/main/java/com/drama/service/CoverGenerationService.java backend/src/main/java/com/drama/controller/AdminController.java
git commit -m "feat: 实现视频帧提取和封面自动生成功能"
```

---

## Task 4: Android - 创建短剧数据模型和API接口

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/dto/SeriesDto.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/data/remote/api/SeriesApi.kt`

- [ ] **Step 1: 创建SeriesDto数据类**

创建文件 `android/app/src/main/java/com/example/dramaapp/data/remote/dto/SeriesDto.kt`:

```kotlin
package com.example.dramaapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeriesDto(
    @SerialName("id")
    val id: Long,

    @SerialName("title")
    val title: String,

    @SerialName("coverUrl")
    val coverUrl: String?,

    @SerialName("description")
    val description: String?,

    @SerialName("totalEpisodes")
    val totalEpisodes: Int?,

    @SerialName("status")
    val status: String?,

    @SerialName("createdAt")
    val createdAt: String,

    @SerialName("updatedAt")
    val updatedAt: String?
)
```

- [ ] **Step 2: 创建SeriesApi接口**

创建文件 `android/app/src/main/java/com/example/dramaapp/data/remote/api/SeriesApi.kt`:

```kotlin
package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.remote.dto.VideoDto
import retrofit2.http.GET
import retrofit2.http.Path

interface SeriesApi {
    @GET("api/series")
    suspend fun getAllSeries(): List<SeriesDto>

    @GET("api/series/{id}")
    suspend fun getSeriesById(@Path("id") id: Long): SeriesDto

    @GET("api/series/{id}/videos")
    suspend fun getSeriesVideos(@Path("id") id: Long): List<VideoDto>
}
```

- [ ] **Step 3: 在DI模块中提供SeriesApi**

修改 `android/app/src/main/java/com/example/dramaapp/di/NetworkModule.kt`,添加:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ... 现有代码 ...

    @Provides
    @Singleton
    fun provideSeriesApi(retrofit: Retrofit): SeriesApi {
        return retrofit.create(SeriesApi::class.java)
    }
}
```

添加导入:

```kotlin
import com.example.dramaapp.data.remote.api.SeriesApi
```

- [ ] **Step 4: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/data/remote/dto/SeriesDto.kt android/app/src/main/java/com/example/dramaapp/data/remote/api/SeriesApi.kt android/app/src/main/java/com/example/dramaapp/di/NetworkModule.kt
git commit -m "feat: 添加短剧数据模型和API接口"
```

---

## Task 5: Android - 创建短剧数据仓库和用例

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/data/repository/SeriesRepository.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesListUseCase.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesVideosUseCase.kt`

- [ ] **Step 1: 创建SeriesRepository**

创建文件 `android/app/src/main/java/com/example/dramaapp/data/repository/SeriesRepository.kt`:

```kotlin
package com.example.dramaapp.data.repository

import com.example.dramaapp.data.remote.api.SeriesApi
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.remote.dto.VideoDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeriesRepository @Inject constructor(
    private val seriesApi: SeriesApi
) {
    suspend fun getAllSeries(): Result<List<SeriesDto>> {
        return try {
            val series = seriesApi.getAllSeries()
            Result.success(series)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSeriesById(seriesId: Long): Result<SeriesDto> {
        return try {
            val series = seriesApi.getSeriesById(seriesId)
            Result.success(series)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSeriesVideos(seriesId: Long): Result<List<VideoDto>> {
        return try {
            val videos = seriesApi.getSeriesVideos(seriesId)
            Result.success(videos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

- [ ] **Step 2: 创建GetSeriesListUseCase**

创建文件 `android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesListUseCase.kt`:

```kotlin
package com.example.dramaapp.domain.usecase

import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.repository.SeriesRepository
import javax.inject.Inject

class GetSeriesListUseCase @Inject constructor(
    private val seriesRepository: SeriesRepository
) {
    suspend operator fun invoke(): Result<List<SeriesDto>> {
        return seriesRepository.getAllSeries()
    }
}
```

- [ ] **Step 3: 创建GetSeriesVideosUseCase**

创建文件 `android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesVideosUseCase.kt`:

```kotlin
package com.example.dramaapp.domain.usecase

import com.example.dramaapp.data.remote.dto.VideoDto
import com.example.dramaapp.data.repository.SeriesRepository
import javax.inject.Inject

class GetSeriesVideosUseCase @Inject constructor(
    private val seriesRepository: SeriesRepository
) {
    suspend operator fun invoke(seriesId: Long): Result<List<VideoDto>> {
        return seriesRepository.getSeriesVideos(seriesId)
    }
}
```

- [ ] **Step 4: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/data/repository/SeriesRepository.kt android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesListUseCase.kt android/app/src/main/java/com/example/dramaapp/domain/usecase/GetSeriesVideosUseCase.kt
git commit -m "feat: 添加短剧数据仓库和用例"
```

---

## Task 6: Android - 创建短剧卡片组件

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/components/SeriesCard.kt`

- [ ] **Step 1: 创建SeriesCard组件**

创建文件 `android/app/src/main/java/com/example/dramaapp/ui/components/SeriesCard.kt`:

```kotlin
package com.example.dramaapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.ui.theme.AppleTextPrimary
import com.example.dramaapp.ui.theme.AppleTextSecondary
import com.example.dramaapp.ui.theme.AppleCardBackground

@Composable
fun SeriesCard(
    series: SeriesDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 封面图片
            AsyncImage(
                model = series.coverUrl,
                contentDescription = series.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 底部渐变遮罩
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(8.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Text(
                        text = series.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    series.totalEpisodes?.let { episodes ->
                        Text(
                            text = "共${episodes}集",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 2: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/components/SeriesCard.kt
git commit -m "feat: 添加短剧卡片组件"
```

---

## Task 7: Android - 修改HomeScreen显示短剧网格

**Files:**
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeScreen.kt`
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeViewModel.kt`

- [ ] **Step 1: 修改HomeViewModel加载短剧数据**

修改 `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeViewModel.kt`:

```kotlin
package com.example.dramaapp.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.domain.usecase.GetSeriesListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getSeriesListUseCase: GetSeriesListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _isSearchMode = MutableStateFlow(false)
    val isSearchMode: StateFlow<Boolean> = _isSearchMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadSeries()
    }

    private fun loadSeries() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            getSeriesListUseCase()
                .onSuccess { series ->
                    _uiState.value = UiState.Success(series)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "加载失败")
                }
        }
    }

    fun toggleSearchMode() {
        _isSearchMode.value = !_isSearchMode.value
        if (!_isSearchMode.value) {
            _searchQuery.value = ""
            loadSeries()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        // 搜索功能暂时保留为空实现，当前版本加载所有短剧
        loadSeries()
    }

    fun retry() {
        loadSeries()
    }

    sealed class UiState {
        data object Loading : UiState()
        data class Success(val series: List<SeriesDto>) : UiState()
        data class Error(val message: String) : UiState()
    }
}
```

- [ ] **Step 2: 修改HomeScreen显示短剧网格**

修改 `android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeScreen.kt`:

```kotlin
package com.example.dramaapp.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.dramaapp.ui.components.SeriesCard
import com.example.dramaapp.ui.navigation.navigateToSeriesDetail
import com.example.dramaapp.ui.navigation.navigateToProfile
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSearchMode by viewModel.isSearchMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchMode) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text("搜索短剧...", color = AppleTextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppleBlue,
                                unfocusedBorderColor = AppleTextSecondary,
                                cursorColor = AppleBlue
                            )
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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
                    }
                },
                actions = {
                    if (isSearchMode) {
                        IconButton(onClick = { viewModel.toggleSearchMode() }) {
                            Icon(Icons.Filled.Close, "Close Search", tint = AppleTextSecondary)
                        }
                    } else {
                        IconButton(onClick = { viewModel.toggleSearchMode() }) {
                            Icon(Icons.Filled.Search, "Search", tint = AppleTextSecondary)
                        }
                        IconButton(onClick = { navigateToProfile(navController) }) {
                            Icon(Icons.Filled.Person, "Profile", tint = AppleTextSecondary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is HomeViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is HomeViewModel.UiState.Success -> {
                val series = state.series
                if (series.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                        Text(
                            if (isSearchMode && searchQuery.isNotEmpty()) "未找到相关短剧"
                            else "暂无短剧",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppleTextSecondary
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        Modifier.fillMaxSize().padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(series, key = { it.id }) { seriesItem ->
                            SeriesCard(
                                series = seriesItem,
                                onClick = { navigateToSeriesDetail(navController, seriesItem.id) }
                            )
                        }
                    }
                }
            }
            is HomeViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, style = MaterialTheme.typography.bodyLarge, color = AppleRed)
                        Button(onClick = { viewModel.retry() }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 3: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeScreen.kt android/app/src/main/java/com/example/dramaapp/ui/screen/home/HomeViewModel.kt
git commit -m "feat: 修改首页显示短剧网格布局"
```

---

## Task 8: Android - 创建短剧详情页面

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailScreen.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailViewModel.kt`

- [ ] **Step 1: 创建SeriesDetailViewModel**

创建文件 `android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailViewModel.kt`:

```kotlin
package com.example.dramaapp.ui.screen.seriesdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.remote.dto.SeriesDto
import com.example.dramaapp.data.remote.dto.VideoDto
import com.example.dramaapp.domain.usecase.GetSeriesVideosUseCase
import com.example.dramaapp.data.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeriesDetailViewModel @Inject constructor(
    private val getSeriesVideosUseCase: GetSeriesVideosUseCase,
    private val seriesRepository: SeriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _series = MutableStateFlow<SeriesDto?>(null)
    val series: StateFlow<SeriesDto?> = _series.asStateFlow()

    fun loadSeriesDetail(seriesId: Long) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            // 并行加载短剧信息和集数列表
            kotlinx.coroutines.async {
                seriesRepository.getSeriesById(seriesId)
                    .onSuccess { series ->
                        _series.value = series
                    }
            }

            getSeriesVideosUseCase(seriesId)
                .onSuccess { videos ->
                    _uiState.value = UiState.Success(videos)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "加载失败")
                }
        }
    }

    sealed class UiState {
        data object Loading : UiState()
        data class Success(val videos: List<VideoDto>) : UiState()
        data class Error(val message: String) : UiState()
    }
}
```

- [ ] **Step 2: 创建SeriesDetailScreen**

创建文件 `android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailScreen.kt`:

```kotlin
package com.example.dramaapp.ui.screen.seriesdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dramaapp.ui.navigation.navigateToVideoDetail
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesDetailScreen(
    navController: NavController,
    seriesId: Long,
    viewModel: SeriesDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val series by viewModel.series.collectAsState()

    LaunchedEffect(seriesId) {
        viewModel.loadSeriesDetail(seriesId)
    }

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = { Text(series?.title ?: "短剧详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is SeriesDetailViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is SeriesDetailViewModel.UiState.Success -> {
                val videos = state.videos

                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // 顶部大封面
                    AsyncImage(
                        model = series?.coverUrl,
                        contentDescription = series?.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // 短剧信息
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = series?.title ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppleTextPrimary
                        )
                        series?.totalEpisodes?.let { episodes ->
                            Text(
                                text = "共${episodes}集",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppleTextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        series?.description?.let { desc ->
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppleTextSecondary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    // 选集标题
                    Text(
                        text = "选集播放",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleTextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )

                    // 集数按钮网格
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        videos.sortedBy { it.episode }.forEach { video ->
                            EpisodeButton(
                                episode = video.episode,
                                onClick = { navigateToVideoDetail(navController, video.id, seriesId) }
                            )
                        }
                    }
                }
            }
            is SeriesDetailViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, style = MaterialTheme.typography.bodyLarge, color = AppleRed)
                        Button(onClick = { viewModel.loadSeriesDetail(seriesId) }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeButton(
    episode: Int,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(64.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)
    ) {
        Text(text = "${episode}", fontSize = 18.sp)
    }
}
```

- [ ] **Step 3: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailScreen.kt android/app/src/main/java/com/example/dramaapp/ui/screen/seriesdetail/SeriesDetailViewModel.kt
git commit -m "feat: 添加短剧详情页面"
```

---

## Task 9: Android - 创建视频详情页面

**Files:**
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailScreen.kt`
- Create: `android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailViewModel.kt`

- [ ] **Step 1: 创建VideoDetailViewModel**

创建文件 `android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailViewModel.kt`:

```kotlin
package com.example.dramaapp.ui.screen.videodetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.Video
import com.example.dramaapp.domain.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoDetailViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _video = MutableStateFlow<Video?>(null)
    val video: StateFlow<Video?> = _video.asStateFlow()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadVideo(videoId: Long) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            videoRepository.getVideo(videoId)
                .onSuccess { video ->
                    _video.value = video
                    _uiState.value = UiState.Success
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "加载失败")
                }
        }
    }

    sealed class UiState {
        data object Loading : UiState()
        data object Success : UiState()
        data class Error(val message: String) : UiState()
    }
}
```

- [ ] **Step 2: 创建VideoDetailScreen**

创建文件 `android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailScreen.kt`:

```kotlin
package com.example.dramaapp.ui.screen.videodetail

import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.example.dramaapp.ui.components.CommentSheet
import com.example.dramaapp.ui.navigation.navigateToFullPlayer
import com.example.dramaapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    navController: NavController,
    videoId: Long,
    seriesId: Long,
    viewModel: VideoDetailViewModel = hiltViewModel()
) {
    val video by viewModel.video.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    LaunchedEffect(videoId) {
        viewModel.loadVideo(videoId)
    }

    LaunchedEffect(video?.videoUrl) {
        video?.videoUrl?.let { url ->
            // 初始化ExoPlayer
            // Note: 实际项目中应该通过DI提供ExoPlayer实例
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer?.release()
        }
    }

    Scaffold(
        containerColor = AppleBackground,
        topBar = {
            TopAppBar(
                title = { Text(video?.title ?: "视频详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppleCardBackground)
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is VideoDetailViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppleBlue)
                }
            }
            is VideoDetailViewModel.UiState.Success -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // 半屏播放器
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        // 播放器视图占位
                        // 实际项目中使用AndroidView包装ExoPlayer
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("播放器区域", color = AppleTextSecondary)
                        }

                        // 全屏按钮
                        IconButton(
                            onClick = { navigateToFullPlayer(navController, videoId) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Filled.Fullscreen, "全屏播放", tint = AppleBlue)
                        }
                    }

                    // 短剧信息卡片
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppleCardBackground),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = video?.title ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = AppleTextPrimary
                            )
                            video?.episode?.let { ep ->
                                Text(
                                    text = "第${ep}集",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppleTextSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            video?.duration?.let { duration ->
                                Text(
                                    text = "时长: ${duration}秒",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AppleTextSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    // 评论区
                    CommentSheet(videoId = videoId)
                }
            }
            is VideoDetailViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text((uiState as VideoDetailViewModel.UiState.Error).message, style = MaterialTheme.typography.bodyLarge, color = AppleRed)
                        Button(onClick = { viewModel.loadVideo(videoId) }, colors = ButtonDefaults.buttonColors(containerColor = AppleBlue)) {
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 3: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailScreen.kt android/app/src/main/java/com/example/dramaapp/ui/screen/videodetail/VideoDetailViewModel.kt
git commit -m "feat: 添加视频详情页面"
```

---

## Task 10: Android - 更新导航路由和导航图

**Files:**
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavigationActions.kt`
- Modify: `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt`

- [ ] **Step 1: 添加新的导航路由**

修改 `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavigationActions.kt`:

```kotlin
package com.example.dramaapp.ui.navigation

import androidx.navigation.NavController

sealed class Screen(val route: String) {
    object VideoList : Screen("video_list")
    object VideoPlayer : Screen("video_player/{videoId}")
    object FullPlayer : Screen("full_player/{videoId}")
    object SeriesDetail : Screen("series_detail/{seriesId}")
    object VideoDetail : Screen("video_detail/{videoId}/{seriesId}")
    object Login : Screen("login")
    object Register : Screen("register")
    object Recover : Screen("recover")
    object Profile : Screen("profile")
}

fun navigateToVideoPlayer(navController: NavController, videoId: Long) {
    navController.navigate("video_player/$videoId")
}

fun navigateToFullPlayer(navController: NavController, videoId: Long) {
    navController.navigate("full_player/$videoId")
}

fun navigateToSeriesDetail(navController: NavController, seriesId: Long) {
    navController.navigate("series_detail/$seriesId")
}

fun navigateToVideoDetail(navController: NavController, videoId: Long, seriesId: Long) {
    navController.navigate("video_detail/$videoId/$seriesId")
}

fun navigateToProfile(navController: NavController) {
    navController.navigate(Screen.Profile.route)
}
```

- [ ] **Step 2: 更新导航图**

修改 `android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt`:

```kotlin
package com.example.dramaapp.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dramaapp.ui.screen.home.HomeScreen
import com.example.dramaapp.ui.screen.player.VideoPlayerScreen
import com.example.dramaapp.ui.screen.player.FullPlayerScreen
import com.example.dramaapp.ui.screen.auth.LoginScreen
import com.example.dramaapp.ui.screen.auth.RegisterScreen
import com.example.dramaapp.ui.screen.auth.RecoverScreen
import com.example.dramaapp.ui.screen.profile.ProfileScreen
import com.example.dramaapp.ui.screen.seriesdetail.SeriesDetailScreen
import com.example.dramaapp.ui.screen.videodetail.VideoDetailScreen

@Composable
fun DramaNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }

        composable(Screen.Recover.route) {
            RecoverScreen(navController = navController)
        }

        composable(Screen.VideoList.route) {
            HomeScreen(navController = navController)
        }

        composable(
            route = Screen.VideoPlayer.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            VideoPlayerScreen(videoId = videoId)
        }

        composable(
            route = Screen.FullPlayer.route,
            arguments = listOf(navArgument("videoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            FullPlayerScreen(
                videoId = videoId,
                videoTitle = "视频播放",
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SeriesDetail.route,
            arguments = listOf(navArgument("seriesId") { type = NavType.LongType })
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getLong("seriesId") ?: return@composable
            SeriesDetailScreen(navController = navController, seriesId = seriesId)
        }

        composable(
            route = Screen.VideoDetail.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType },
                navArgument("seriesId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            val seriesId = backStackEntry.arguments?.getLong("seriesId") ?: return@composable
            VideoDetailScreen(navController = navController, videoId = videoId, seriesId = seriesId)
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}
```

- [ ] **Step 3: 提交代码**

```bash
git add android/app/src/main/java/com/example/dramaapp/ui/navigation/NavigationActions.kt android/app/src/main/java/com/example/dramaapp/ui/navigation/NavGraph.kt
git commit -m "feat: 更新导航支持短剧分类展示"
```

---

## 成功标准

1. ✅ 首页显示所有短剧(网格卡片布局)
2. ✅ 点击短剧进入详情页,显示所有集数
3. ✅ 点击集数按钮跳转到视频详情页(半屏播放器 + 信息 + 评论)
4. ✅ 视频详情页可点击全屏按钮进入全屏播放
5. ✅ 短剧有封面图显示
6. ✅ 支持手动上传/更换封面
7. ✅ 支持自动生成封面(从第1集抽取帧)

---

## 注意事项

1. **数据库迁移:** Series表的coverUrl字段已存在,无需迁移
2. **MinIO存储:** 封面图片存储在`covers/`文件夹,视频在`videos/`文件夹
3. **JavaCV依赖:** 编译时会下载较大,建议使用国内Maven镜像
4. **ExoPlayer初始化:** VideoDetailScreen中的播放器需要在实际项目中通过DI正确初始化
5. **测试数据:** 建议在开发环境中先创建几部测试短剧和视频数据
