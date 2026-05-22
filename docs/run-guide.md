# 运行指南

## 环境要求

- Java 17+
- Maven 3.6+
- Android Studio (用于Android开发)
- IDEA或Eclipse (用于后端开发)

## 1. 启动后端服务

### 方式A：使用开发配置（推荐，无需MySQL/Redis）

**在IDEA中：**

1. 打开项目 `D:\DY\backend`
2. 找到主类：`src/main/java/com/drama/DramaApplication.java`
3. 右键 → Run 'DramaApplication'
4. **编辑运行配置**：
   - Active profiles: `dev`
   - VM options: `-Dspring.profiles.active=dev`

**或使用命令行：**
```bash
cd D:\DY\backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**访问：**
- API: http://localhost:8080
- H2控制台: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - User: `sa`
  - Password: (空)

### 方式B：使用生产配置（需要MySQL + Redis）

**启动MySQL和Redis：**
```bash
# Windows: 启动MySQL服务和Redis服务
# MySQL: 确保MySQL服务运行在3306端口
# Redis: 运行redis-server
```

**创建数据库：**
```sql
CREATE DATABASE drama_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**启动后端：**
```bash
cd D:\DY\backend
mvn spring-boot:run
```

## 2. 打包Android应用

### 在Android Studio中：

1. 打开项目：`D:\DY\android`
2. 等待Gradle同步完成
3. **打包Debug APK：**
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - APK位置：`D:\DY\android\app\build\outputs\apk\debug\app-debug.apk`

4. **打包Release APK：**
   - Build → Generate Signed Bundle / APK
   - 选择APK
   - 创建或选择密钥库
   - 选择release构建变体

### 使用命令行：

```bash
cd D:\DY\android

# Debug APK
gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk

# Release APK (需要签名配置)
gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

## 3. 安装和运行

**安装APK到设备/模拟器：**

```bash
# 使用adb安装
adb install D:\DY\android\app\build\outputs\apk\debug\app-debug.apk

# 或在Android Studio中：
# Run → Run 'app' (Shift+F10)
```

## 4. API端点

后端启动后，可访问：

- `GET /api/videos` - 获取视频列表
- `GET /api/videos/{id}` - 获取视频详情
- `GET /api/videos/{id}/highlights` - 获取视频高亮
- `POST /api/interactions` - 创建互动
- `GET /api/interactions/{videoId}/stats` - 获取互动统计
- `GET /api/branches/{videoId}` - 获取分支选项
- `POST /api/branches/generate` - AI生成内容

## 5. 测试完整流程

1. 启动后端（使用dev配置）
2. 打包Android APK
3. 安装到模拟器或设备
4. 在Android应用中，API地址配置为：`http://10.0.2.2:8080`（模拟器访问本机）
   或 `http://localhost:8080`（真机需要修改为电脑IP）

## 常见问题

### Q: 后端启动失败，端口被占用
A: 修改 `application.yml` 中的 `server.port`

### Q: Android构建失败
A: 确保：
- Gradle JDK设置为Java 17
- 已清理缓存：File → Invalidate Caches → Invalidate and Restart
- 网络正常，代理已配置

### Q: API连接失败
A: 检查：
- 后端是否启动成功
- 防火墙是否允许8080端口
- Android应用中的API地址是否正确

## 技术栈

**后端：**
- Spring Boot 3.2.0
- Spring WebFlux (响应式)
- Spring Data JPA
- MySQL 8.0 / H2 (dev)
- Redis
- Claude API (Anthropic SDK)

**Android：**
- Kotlin 1.8.20
- Jetpack Compose
- Hilt依赖注入
- Retrofit + OkHttp
- ExoPlayer 2.19.1
- Room数据库
- MVVM + Clean Architecture