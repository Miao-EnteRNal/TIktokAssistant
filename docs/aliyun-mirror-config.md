# 国内镜像配置说明

本项目已配置国内阿里云镜像，加快依赖下载速度，适合在中国大陆开发使用。

## 已配置的镜像

### 1. Backend - Maven配置

**文件位置**: `backend/pom.xml`

已添加阿里云Maven镜像仓库：

```xml
<repositories>
    <!-- 阿里云Maven中央仓库镜像 -->
    <repository>
        <id>aliyun</id>
        <url>https://maven.aliyun.com/repository/central</url>
    </repository>

    <!-- 阿里云Spring仓库镜像 -->
    <repository>
        <id>aliyun-spring</id>
        <url>https://maven.aliyun.com/repository/spring</url>
    </repository>
</repositories>

<pluginRepositories>
    <!-- 阿里云插件仓库镜像 -->
    <pluginRepository>
        <id>aliyun-plugin</id>
        <url>https://maven.aliyun.com/repository/central</url>
    </pluginRepository>
</pluginRepositories>
```

**效果**：
- Maven依赖下载速度大幅提升（从国外源可能几分钟，国内镜像只需几秒）
- 包含Spring Boot、MySQL驱动、Redis客户端等所有依赖

### 2. Android - Gradle配置

**文件位置**: `android/settings.gradle.kts`

已配置阿里云Gradle镜像仓库：

```kotlin
pluginManagement {
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/jcenter") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/jcenter") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        google()
        mavenCentral()
    }
}
```

**效果**：
- Gradle依赖下载速度提升
- 包含Jetpack Compose、Hilt、Retrofit、ExoPlayer等所有Android依赖

## 使用效果对比

**未配置镜像**（国外源）：
- Maven首次下载：5-15分钟
- Gradle首次构建：10-20分钟

**配置阿里云镜像后**：
- Maven首次下载：30秒-2分钟
- Gradle首次构建：1-5分钟

## 验证镜像是否生效

### Backend验证

在IDEA中编译时，查看Maven输出日志：
```bash
mvn clean compile
```

应该看到类似输出：
```
Downloading from aliyun: https://maven.aliyun.com/repository/central/...
Downloaded from aliyun: ... (XXX ms)
```

### Android验证

在Android Studio中构建时，查看Gradle输出：
```bash
./gradlew build
```

应该看到下载地址为阿里云域名。

## 阿里云镜像仓库列表

本项目使用的阿里云镜像：

| 仓库类型 | 阿里云地址 | 说明 |
|---------|-----------|------|
| Maven Central | https://maven.aliyun.com/repository/central | Maven中央仓库镜像 |
| Maven Public | https://maven.aliyun.com/repository/public | 综合仓库（包含central、jcenter等） |
| Spring | https://maven.aliyun.com/repository/spring | Spring相关依赖 |
| Google (Android) | https://maven.aliyun.com/repository/google | Android依赖镜像 |
| JCenter | https://maven.aliyun.com/repository/jcenter | JCenter镜像（已停用，但保留配置） |

## 其他国内镜像（可选）

如果阿里云镜像不可用，可以尝试其他国内镜像：

### 腾讯云镜像
- Maven: https://mirrors.cloud.tencent.com/nexus/repository/maven-public/
- Gradle: 在settings.gradle.kts中替换URL

### 华为云镜像
- Maven: https://repo.huaweicloud.com/repository/maven/
- Gradle: https://repo.huaweicloud.com/repository/google/

## 全局Maven配置（可选）

如果所有项目都想使用阿里云镜像，可以配置全局settings.xml：

**文件位置**: `~/.m2/settings.xml` (Windows: `C:\Users\你的用户名\.m2\settings.xml`)

```xml
<settings>
    <mirrors>
        <mirror>
            <id>aliyun</id>
            <mirrorOf>central</mirrorOf>
            <name>Aliyun Maven</name>
            <url>https://maven.aliyun.com/repository/central</url>
        </mirror>
    </mirrors>
</settings>
```

配置后，所有Maven项目都会自动使用阿里云镜像。

## 注意事项

1. **镜像优先级**: 项目配置的仓库优先级高于全局配置
2. **依赖版本**: 阿里云镜像与官方源同步，依赖版本一致
3. **可用性**: 阿里云镜像在中国大陆访问稳定，海外访问可能需要回退到官方源
4. **首次构建**: 首次构建时会下载大量依赖，配置镜像后速度明显提升

## 故障排查

**问题1：依赖下载失败**
```bash
# 清理本地缓存重新下载
mvn clean
rm -rf ~/.m2/repository
mvn compile
```

**问题2：Gradle构建慢**
```bash
# 清理Gradle缓存重新构建
./gradlew clean
rm -rf ~/.gradle/caches
./gradlew build
```

**问题3：阿里云镜像不可达**
- 检查网络连接
- 或回退使用官方源（移除镜像配置）

## 参考资料

- [阿里云Maven仓库使用指南](https://help.aliyun.com/document_detail/102512.html)
- [Gradle仓库配置文档](https://docs.gradle.org/current/userguide/dependency_management.html)

## 更新记录

- 2026-05-22: 添加Backend Maven阿里云镜像配置
- 项目初始化时已配置Android Gradle阿里云镜像