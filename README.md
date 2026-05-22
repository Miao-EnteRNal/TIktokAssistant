# Drama Interactive Platform

A modern interactive short drama streaming platform that enables real-time audience engagement through highlights, story branches, and AI-generated content.

## Architecture

```
+------------------+     +------------------+     +------------------+
|                  |     |                  |     |                  |
|   Android App    |-----|   Spring Boot    |-----|    Claude AI     |
|   (Jetpack       |     |   Backend        |     |    API           |
|   Compose)       |     |   (WebFlux)      |     |                  |
|                  |     |                  |     |                  |
+------------------+     +--------+---------+     +------------------+
                         |        |
                         |        |
         +---------------+--------+---------------+
         |               |        |               |
         |               |        |               |
+--------v--------+     |  +-----v------+     +---v---+
|                 |     |  |            |     |       |
|    MySQL 8.0    |     |  |   Redis    |     |  COS  |
|    (Database)   |     |  |   (Cache)  |     | (OSS) |
|                 |     |  |            |     |       |
+-----------------+     |  +------------+     +-------+
                        |
                        |
                  +-----v------+
                  |            |
                  |   Nginx    |
                  | (Reverse   |
                  |  Proxy)    |
                  |            |
                  +------------+
```

## Tech Stack

### Backend

| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.x | Application framework |
| Spring WebFlux | 3.x | Reactive REST API |
| Spring Data JPA | 3.x | Database ORM |
| Spring Data Redis | 3.x | Redis integration |
| MySQL | 8.0 | Primary database |
| Redis | 7.x | Caching & session storage |
| Claude API | Sonnet 4 | AI content generation |
| SSE | - | Real-time streaming |

### Android

| Technology | Version | Purpose |
|------------|---------|---------|
| Kotlin | 1.9+ | Primary language |
| Jetpack Compose | 2024+ | Modern UI toolkit |
| Hilt | 2.x | Dependency injection |
| ExoPlayer | 2.19+ | Video playback |
| OkHttp SSE | 4.x | SSE client |
| Room | 2.x | Local database |
| Retrofit | 2.x | Network client |
| Coroutines | 1.7+ | Async operations |

## Features

### Core Features

- **短剧列表和播放**: Browse and stream short drama videos with smooth playback
- **高光点实时互动**: Real-time interaction markers during video playback
- **剧情分支选择**: Choose different story paths to create unique viewing experiences
- **AI内容生成**: Generate personalized content using Claude AI
- **SSE实时推送**: Server-Sent Events for real-time updates without polling

### Highlight Types

| Type | Chinese | Description |
|------|---------|-------------|
| `conflict` | 冲突点 | Key conflict moments in the story |
| `reversal` | 反转点 | Plot twist moments |
| `sweet` | 甜蜜点 | Heartwarming romantic moments |

### Branch Types

| Type | Description |
|------|-------------|
| `preset` | Pre-defined story branches |
| `ai_generated` | AI-generated custom content |

## Project Structure

```
D:/DY/
|-- backend/                    # Spring Boot backend
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/com/drama/
|   |   |   |   |-- controller/    # REST controllers
|   |   |   |   |-- service/       # Business logic
|   |   |   |   |-- repository/    # Data access
|   |   |   |   |-- entity/        # JPA entities
|   |   |   |   |-- dto/           # Data transfer objects
|   |   |   |   |-- config/        # Configuration classes
|   |   |   |   |-- sse/           # SSE implementation
|   |   |   |-- resources/
|   |   |   |   |-- application.yml
|   |   |-- test/                  # Unit tests
|   |-- pom.xml                   # Maven dependencies
|
|-- android/                    # Android application
|   |-- app/
|   |   |-- src/
|   |   |   |-- main/
|   |   |   |   |-- java/com/example/dramaapp/
|   |   |   |   |   |-- ui/            # Compose screens
|   |   |   |   |   |-- data/
|   |   |   |   |   |   |-- remote/    # API clients
|   |   |   |   |   |   |-- local/    # Room database
|   |   |   |   |   |   |-- repository/ # Data layer
|   |   |   |   |   |-- di/           # Hilt modules
|   |   |   |   |-- res/             # Resources
|   |   |   |-- androidTest/         # Instrumented tests
|   |   |-- build.gradle.kts
|
|-- docs/                       # Documentation
|   |-- deployment/             # Deployment guides
|   |-- code-review-checklist.md
|   |-- testing-checklist.md
|   |-- project-delivery.md
|
|-- README.md                   # This file
```

## Setup Instructions

### Backend Setup

#### Prerequisites

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.x+

#### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-org/drama-platform.git
   cd drama-platform/backend
   ```

2. **Configure MySQL**
   ```sql
   CREATE DATABASE drama_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'drama_user'@'localhost' IDENTIFIED BY 'your_password';
   GRANT ALL PRIVILEGES ON drama_platform.* TO 'drama_user'@'localhost';
   ```

3. **Configure Redis**
   ```bash
   # Start Redis server
   redis-server
   # Or with Docker
   docker run -d -p 6379:6379 redis:7-alpine
   ```

4. **Set environment variables**
   ```bash
   export CLAUDE_API_KEY=your-api-key
   export MYSQL_PASSWORD=your_password
   export REDIS_PASSWORD=your_redis_password
   ```

5. **Update application.yml**
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/drama_platform
       username: drama_user
       password: ${MYSQL_PASSWORD}
     data:
       redis:
         host: localhost
         port: 6379
         password: ${REDIS_PASSWORD}
   claude:
     api-key: ${CLAUDE_API_KEY}
   ```

6. **Build and run**
   ```bash
   mvn clean package -DskipTests
   java -jar target/drama-platform-0.0.1-SNAPSHOT.jar
   
   # Or with Maven directly
   mvn spring-boot:run
   ```

7. **Verify**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

### Android Setup

#### Prerequisites

- Android Studio 2023.1+ (Hedgehog/Iguana)
- Android SDK 34
- Kotlin plugin installed
- Minimum device: Android 8.0 (API 26)

#### Installation

1. **Open Android Studio**

2. **Import project**
   ```
   File > Open > Select android folder
   ```

3. **Sync Gradle**
   - Click "Sync Project with Gradle Files"

4. **Configure emulator**
   - Create a new virtual device: Pixel 5 or similar
   - System image: API 34 (Android 14)
   - Or use a physical device with USB debugging enabled

5. **Run the app**
   - Click Run button (green play icon)
   - Select device/emulator

6. **Update API URL (if needed)**
   
   Edit `NetworkModule.kt`:
   ```kotlin
   private const val BASE_URL = "http://10.0.2.2:8080/api/"  // Emulator
   // or
   private const val BASE_URL = "http://localhost:8080/api/"  // Physical device
   ```

## API Documentation

### Videos API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/videos` | Get all videos |
| GET | `/api/videos/{id}` | Get video by ID |
| GET | `/api/videos/series/{seriesId}` | Get videos by series ID |

### Highlights API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/highlights/{id}` | Get highlight by ID |
| GET | `/api/highlights/video/{videoId}` | Get highlights by video ID |

### Branches API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/branches/{id}` | Get branch by ID |
| GET | `/api/branches/video/{videoId}` | Get branches by video ID |
| POST | `/api/branches/generate` | Generate AI content |

**Generate Content Request Body:**
```json
{
  "prompt": "Generate a romantic scene description",
  "context": {
    "branchId": 1,
    "previousContent": "...",
    "userPreferences": {...}
  }
}
```

### Interactions API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/interactions` | Create interaction |
| GET | `/api/interactions/count/{highlightId}` | Get interaction count |
| GET | `/api/interactions/stream/{videoId}` | SSE stream of interactions |

**Create Interaction Parameters:**
```
highlightId: Long
userId: Long  
type: String (REACTION, COMMENT, etc.)
content: String
```

### SSE Endpoints

All SSE endpoints return `text/event-stream` content type:

```
GET /api/interactions/stream/{videoId}
``

Response format:
```
data: {"highlightId":1,"count":42,"type":"REACTION"}

data: {"highlightId":2,"count":15,"type":"REACTION"}
```

## Screenshots

> Screenshots placeholder - Add actual screenshots here

| Screen | Description |
|--------|-------------|
| ![Video List](screenshots/video-list.png) | Main video browsing screen |
| ![Video Player](screenshots/video-player.png) | Video playback with highlights |
| ![Branch Selection](screenshots/branch-selection.png) | Story branch choice dialog |
| ![AI Generation](screenshots/ai-generation.png) | AI content generation result |

## Demo Video

> Demo placeholder - Add demo video/GIF link here

[Demo Video](https://youtube.com/placeholder-link)

## Deployment Guides

Comprehensive deployment documentation is available:

- [Tencent Cloud Setup Guide](docs/deployment/tencent-cloud-setup.md)
- [Backend Deployment Guide](docs/deployment/backend-deployment-guide.md)
- [Nginx Configuration Guide](docs/deployment/nginx-configuration.md)
- [Android Production Build Guide](docs/deployment/android-production-build.md)
- [Sample Data SQL Script](docs/deployment/sample-data.sql)

## Testing

### Backend Tests

```bash
cd backend
mvn test

# Run specific test class
mvn test -Dtest=VideoControllerTest

# Run with coverage
mvn test jacoco:report
```

### Android Tests

```bash
cd android

# Unit tests
./gradlew test

# Instrumented tests (requires connected device)
./gradlew connectedAndroidTest
```

## Performance Considerations

- **Video Storage**: Use CDN (Tencent COS + CDN) for optimal video delivery
- **Redis Caching**: Cache frequently accessed video metadata
- **SSE Connections**: Configure Nginx with long timeouts (86400s)
- **Connection Pooling**: HikariCP with appropriate pool sizes
- **Async Operations**: Use WebFlux reactive programming throughout

## Security

- **HTTPS**: All production traffic over TLS 1.2+
- **API Keys**: Stored as environment variables, never in code
- **SQL Injection**: Protected by JPA/Hibernate
- **Rate Limiting**: Configured in Nginx
- **Input Validation**: DTO validation on all endpoints

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

MIT License - See LICENSE file for details

## Contact

Drama Platform Team - drama-platform@example.com

---

Built with Spring Boot, Jetpack Compose, and Claude AI