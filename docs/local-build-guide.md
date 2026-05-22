# 本地编译测试指南

## 前置要求

### 1. 数据库配置
在运行测试前，需要配置数据库：

**开发环境（使用H2内存数据库）**：
测试类已配置使用H2内存数据库，无需额外配置，测试可以直接运行。

**生产环境（使用MySQL）**：
需要安装MySQL 8.0并配置连接：

```yaml
# application.yml 当前配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/drama_db?useSSL=false&serverTimezone=UTC
    username: root
    password: root123
```

如果MySQL未安装或密码不同，请修改此配置。

### 2. Redis配置（可选）
Redis用于缓存和SSE，本地测试可以暂时禁用：
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

### 3. Claude API配置（可选）
AI内容生成功能需要Claude API密钥：
```yaml
claude:
  api:
    key: ${CLAUDE_API_KEY:your-default-key-here}
```

测试环境不需要真实密钥，服务有fallback机制。

## 编译步骤（IDEA）

### 方式1：使用Maven工具窗口

1. **打开Maven面板**
   - View → Tool Windows → Maven
   - 或右侧边栏点击"Maven"

2. **执行构建**
   ```
   Drama Platform (root)
   ├── Lifecycle
   │   ├── clean        (清理构建产物)
   │   ├── compile      (编译源代码)
   │   ├── test         (运行单元测试)
   │   ├── package      (打包为JAR)
   │   └── install      (安装到本地仓库)
   ```

   **推荐顺序**：
   - clean → package （跳过测试）
   - 或 clean → test → package （完整测试）

### 方式2：使用IDEA Terminal

在IDEA底部打开Terminal标签页，运行：

```bash
# 清理并编译（跳过测试）
mvn clean package -DskipTests

# 或完整构建（包含测试）
mvn clean package

# 仅运行测试
mvn test

# 查看依赖树
mvn dependency:tree
```

## 测试项目

### 运行特定测试

在IDEA中：
1. 打开测试文件（如 `VideoControllerTest.java`）
2. 右键点击类名或测试方法名
3. 选择 "Run 'VideoControllerTest'" 或 "Run 'testGetAllVideos()'"

### 运行所有测试

```bash
mvn test
```

**预期测试结果**：
- ✅ SeriesTest - 实体基本测试
- ✅ SeriesRepositoryTest - Repository测试
- ✅ VideoServiceImplTest - Service层测试
- ✅ VideoControllerTest - Controller测试
- ✅ AIContentServiceImplTest - AI服务测试
- ✅ Integration Tests - 集成测试（需要H2数据库）

**注意**：部分测试可能因环境缺失（如Redis未启动）而失败，这是正常的。

## 启动应用

### 方式1：IDEA运行

1. 打开 `DramaApplication.java`
2. 右键点击类名
3. 选择 "Run 'DramaApplication'"
4. 或点击类旁边的绿色运行按钮

### 方式2：命令行运行

```bash
# 编译后运行
java -jar target/drama-platform-1.0.0.jar
```

**启动后验证**：
访问 http://localhost:8080/actuator/health
应该返回：{"status":"UP"}

## 打包产物

成功编译后，在 `backend/target/` 目录下会生成：

```
target/
├── drama-platform-1.0.0.jar          (可执行JAR)
├── classes/                          (编译后的class文件)
├── test-classes/                     (测试class文件)
└── surefire-reports/                 (测试报告)
```

## 测试API

启动应用后，可以使用以下命令测试API：

```bash
# 获取视频列表（需要先插入数据）
curl http://localhost:8080/api/videos

# 健康检查
curl http://localhost:8080/actuator/health

# 或使用IDEA内置HTTP Client
# 在项目中创建 test-api.http 文件
```

## 常见问题

### 1. MySQL连接失败
```
解决方案：
- 安装MySQL 8.0
- 创建数据库：CREATE DATABASE drama_db;
- 或修改application.yml使用H2（临时测试）
```

### 2. Redis连接失败
```
解决方案：
- 安装Redis
- 或暂时禁用Redis缓存（测试环境）
```

### 3. Maven依赖下载慢
```
解决方案：
- 配置阿里云镜像
- 或使用IDEA代理设置
```

### 4. 测试失败
```
检查项：
- 查看surefire-reports目录下的失败报告
- 确认依赖是否完整下载
- 检查数据库连接配置
```

## 下一步

编译成功后：
1. 部署到腾讯云服务器（参考 docs/deployment/backend-deployment-guide.md）
2. 初始化示例数据（执行 docs/deployment/sample-data.sql）
3. 测试Android客户端连接后端