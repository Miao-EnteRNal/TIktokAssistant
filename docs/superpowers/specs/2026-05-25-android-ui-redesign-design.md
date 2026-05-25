# 剧说 Android客户端 UI重构设计文档

> **设计师:** Claude Code
> **日期:** 2026-05-25
> **版本:** 1.0

## 概述

本次设计重构旨在将"剧说"Android客户端UI升级为苹果风格简约设计，并新增核心社交功能：全屏播放器、弹幕系统、评论区、用户认证系统。

### 目标

1. UI视觉风格统一为苹果简约白色系
2. 实现类似B站的全屏播放体验
3. 弹幕系统支持开关、字号、透明度控制
4. 底部弹出评论区，支持点赞、回复、嵌套评论
5. 用户注册/登录/密保找回密码（单密保问题）

### 目标用户

- 短剧爱好者
- 移动端用户（以Android为主）
- 18-35岁主流观影人群

---

## 视觉风格

### 设计理念

采用苹果(Apple)简约设计哲学：整体白色、柔和、留白充足、层次分明。

### 色彩体系

| 用途 | 颜色值 | 说明 |
|------|--------|------|
| 主色 | `#007aff` | 按钮、图标激活态、链接 |
| 辅助色 | `#5856d6` | 渐变搭配 |
| 背景色 | `#f5f5f7` | 页面背景 |
| 卡片背景 | `#ffffff` | 内容卡片 |
| 主文字 | `#1d1d1f` | 标题、重要内容 |
| 辅助文字 | `#86868b` | 描述、时间、次要信息 |
| 分割线 | `#e5e5e5` | 轻分割 |
| 警示色 | `#ff3b30` | 点赞激活态 |
| 弹幕高亮色 | `#ffeb3b` / `#4fc3f7` | 弹幕特殊颜色 |

### 字体规范

- **系统字体:** -apple-system, BlinkMacSystemFont, sans-serif（Android端使用Noto Sans）
- **标题:** 20-28px, font-weight: 700
- **正文:** 14-16px, font-weight: 400-500
- **辅助文字:** 10-13px, font-weight: 400

### 图标规范

**重要:** 使用矢量图标，不使用emoji。

- **图标库:** Material Design Icons 或 Phosphor Icons
- **导航图标:** 24px
- **列表图标:** 16-18px
- **按钮图标:** 20-22px
- **颜色:** 激活态 #007aff，默认态 #86868b
- **播放按钮:** 渐变背景 + 毛玻璃效果（backdrop-filter: blur(10px)）

### 圆角规范

| 元素 | 圆角 |
|------|------|
| 卡片 | 16px |
| 按钮 | 12px |
| 输入框 | 10px |
| 头像 | 50%（圆形） |
| Logo | 18px |
| 标签 | 4px |

---

## 首页设计

### 结构

```
┌─────────────────────┐
│ 顶部导航栏          │ ← Logo + 搜索 + 用户头像
├─────────────────────┤
│ 视频卡片列表        │ ← 垂直滚动
│  - 视频封面         │
│  - 播放按钮         │
│  - 标题             │
│  - 统计数据         │
├─────────────────────┤
│ 底部Tab栏           │ ← 首页/发现/追剧/我的
└─────────────────────┘
```

### 视频卡片

- **封面:** 16:9比例，深色渐变背景占位
- **时长标签:** 右下角，黑底白字，毛玻璃效果
- **播放按钮:** 居中，半透明白色圆形 + 渐变背景
- **标题:** 16px, font-weight: 600, 单行截断
- **统计:** 红心图标（点赞数）、气泡图标（评论数）、转发图标（分享数）

---

## 播放器 + 弹幕系统

### 全屏播放器界面

```
┌─────────────────────┐
│ ← 返回  剧名  ⚙设置 │ ← 顶部控制栏（渐变遮罩）
├─────────────────────┤
│                     │
│     视频内容        │
│                     │
│   ╭───╮            │ ← 中央播放/暂停按钮
│   │ ▶ │            │   （毛玻璃效果）
│   ╰───╯            │
│                     │
│ ← 弹幕飘过...      │ ← 弹幕层
├─────────────────────┤
│ ━━━━━━━●━━━━━━━    │ ← 进度条
│ 01:15    03:24     │
│ ⏮ ▶ ⏭  [弹幕] 📹  │ ← 底部控制栏
└─────────────────────┘
```

### 弹幕控制面板

点击弹幕图标后展开控制面板：

| 控制项 | 类型 | 选项 |
|--------|------|------|
| 弹幕显示 | Toggle开关 | 开启/关闭 |
| 弹幕字号 | 三选一 | 小 / 中 / 大 |
| 弹幕透明度 | 滑块 | 0% - 100%（默认60%） |

### 弹幕渲染规格

- **弹幕字体:** 13-16px（根据用户选择）
- **文字阴影:** 1px 1px 2px rgba(0,0,0,0.8)（保证可读性）
- **弹幕速度:** 8-12秒穿越屏幕（随机分布）
- **弹幕密度:** 同一时间最多5条弹幕
- **弹幕位置:** 随机分布在15%-75%垂直位置

### 弹幕数据结构

```json
{
  "id": "dm_001",
  "content": "这也太好看了吧！",
  "color": "#ffffff",
  "fontSize": "medium",
  "timestamp": 45.5,
  "userId": 12345
}
```

### 弹幕传输

- 使用Server-Sent Events (SSE)实时推送
- 客户端发送弹幕：POST /api/videos/{id}/barrage
- 客户端接收弹幕：GET /api/videos/{id}/barrage/stream

---

## 评论区设计

### 交互模式

**底部弹出式评论面板** - 不影响视频播放，可拖动关闭。

### 结构

```
┌─────────────────────────────┐
│ 评论 (1,280)  最热 | 最新  ✕│ ← 评论头部
├─────────────────────────────┤
│ ┌───┐ 小明同学 [UP主置顶]   │ ← 评论项1
│ │头│ 这部剧真的太好看了！   │
│ │像│ 2小时前 ❤2.3k  💬回复  │
│ └───┘                       │
│   ┌───┐ └─追剧达人：同感！  │ ← 子评论
│   │小│   3小时前 ·赞128     │
│   │头│                       │
│   └───┘                      │
├─────────────────────────────┤
│ ┌───┐ 剧荒少女              │ ← 评论项2
│ │头│ 终于找到好看的了 💕    │
│ │像│ 5小时前 ❤856  💬回复   │
│ └───┘                       │
├─────────────────────────────┤
│ 发一条友善的评论吧... 😊 ➤ │ ← 评论输入框
└─────────────────────────────┘
```

### 评论功能要点

1. **排序切换:** 最热 / 最新
2. **评论操作:** 点赞、回复
3. **嵌套评论:** 支持二级子评论
4. **UP主置顶:** 可标记置顶评论（橙色标签）
5. **表情发送:** 输入框右侧表情图标
6. **发送按钮:** 右侧发送箭头

### 评论数据结构

```json
{
  "id": "comment_001",
  "content": "这部剧真的太好看了！",
  "userId": 1001,
  "userName": "小明同学",
  "avatar": "https://...",
  "timestamp": "2026-05-25T10:30:00Z",
  "likes": 2300,
  "isPinned": true,
  "replies": [
    {
      "id": "reply_001",
      "content": "同感！",
      "userId": 1002,
      "userName": "追剧达人",
      "timestamp": "2026-05-25T11:00:00Z",
      "likes": 128
    }
  ]
}
```

---

## 用户系统设计

### 登录页面

```
┌─────────────────────────────┐
│        ╭───────╮            │
│        │ Logo  │            │ ← 渐变Logo
│        │  ▶   │            │
│        ╰───────╯            │
│         剧 说               │
│     精彩短剧，一键追更       │
├─────────────────────────────┤
│  用户名                     │
│  ┌───────────────────────┐  │
│  │👤 请输入用户名         │  │
│  └───────────────────────┘  │
│  密码                       │
│  ┌───────────────────────┐  │
│  │🔒 请输入密码     👁    │  │
│  └───────────────────────┘  │
│  ☑ 记住密码    忘记密码？   │
├─────────────────────────────┤
│  ┌───────────────────────┐  │
│  │       登    录        │  │ ← 蓝色按钮
│  └───────────────────────┘  │
│  ───── 还没有账号？─────    │
│         立即注册            │ ← 蓝色链接
├─────────────────────────────┤
│ 登录即表示同意              │
│ 《用户协议》和《隐私政策》   │
└─────────────────────────────┘
```

### 注册页面

```
┌─────────────────────────────┐
│       创建账号              │
│   加入剧说，开启追剧之旅     │
├─────────────────────────────┤
│  用户名                     │
│  ┌───────────────────────┐  │
│  │👤 设置用户名           │  │
│  │  （4-16位字母数字）    │  │
│  └───────────────────────┘  │
│  密码                       │
│  ┌───────────────────────┐  │
│  │🔒 设置密码（6-20位）   │  │
│  └───────────────────────┘  │
│  确认密码                   │
│  ┌───────────────────────┐  │
│  │🔒 再次输入密码         │  │
│  └───────────────────────┘  │
│  密保问题                   │
│  ┌───────────────────────┐  │
│  │您的出生城市是？        │  │ ← 预设问题（固定）
│  └───────────────────────┘  │
│  用于找回密码               │
│  密保答案                   │
│  ┌───────────────────────┐  │
│  │📝 请输入密保答案       │  │
│  └───────────────────────┘  │
├─────────────────────────────┤
│  ┌───────────────────────┐  │
│  │       注    册        │  │ ← 蓝色按钮
│  └───────────────────────┘  │
│  已有账号？  去登录         │
└─────────────────────────────┘
```

### 密保找回密码页面

```
┌─────────────────────────────┐
│       找回密码              │
│   通过密保问题重置密码       │
├─────────────────────────────┤
│  用户名                     │
│  ┌───────────────────────┐  │
│  │👤 请输入用户名         │  │
│  └───────────────────────┘  │
│  密保问题                   │
│  ┌───────────────────────┐  │
│  │您的出生城市是？        │  │ ← 显示用户注册时的问题
│  └───────────────────────┘  │
│  密保答案                   │
│  ┌───────────────────────┐  │
│  │📝 请输入密保答案       │  │
│  └───────────────────────┘  │
├─────────────────────────────┤
│  ┌───────────────────────┐  │
│  │       验    证        │  │ ← 蓝色按钮
│  └───────────────────────┘  │
│       返回登录              │
└─────────────────────────────┘
```

### 用户认证流程

#### 注册流程

1. 用户输入用户名（4-16位字母数字）
2. 用户输入密码（6-20位）
3. 用户确认密码
4. 用户查看预设密保问题（固定："您的出生城市是？"）
5. 用户输入密保答案
6. 点击注册 → 后端验证 → 存储用户信息 → 返回成功

#### 登录流程

1. 用户输入用户名
2. 用户输入密码
3. 可选勾选"记住密码"
4. 点击登录 → 后端验证 → 返回Token → 存储本地

#### 找回密码流程

1. 用户输入用户名
2. 后端返回该用户的密保问题
3. 用户输入密保答案
4. 点击验证 → 后端验证答案 → 允许重置密码
5. 用户设置新密码

### 用户数据结构

```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(16) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  security_question VARCHAR(100) NOT NULL DEFAULT '您的出生城市是？',
  security_answer_hash VARCHAR(255) NOT NULL,
  avatar VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 密码存储规范

- **密码:** 使用BCrypt加密存储
- **密保答案:** 同样使用BCrypt加密存储
- **不使用邮箱验证:** 所有认证仅需用户名+密码+密保问题

---

## 技术实现要点

### Android端

#### 技术栈

- **UI框架:** Jetpack Compose + Material Design 3
- **视频播放:** ExoPlayer
- **弹幕渲染:** 自定义Canvas Overlay或DanmakuView库
- **网络请求:** Retrofit + OkHttp
- **依赖注入:** Hilt
- **本地存储:** DataStore（用户Token、偏好设置）

#### 弹幕实现方案

**方案A: Canvas Overlay（推荐）**

```kotlin
@Composable
fun DanmakuOverlay(
  danmakuList: List<Danmaku>,
  isVisible: Boolean,
  fontSize: DanmakuSize,
  transparency: Float
) {
  if (!isVisible) return

  Canvas(modifier = Modifier.fillMaxSize()) {
    danmakuList.forEach { danmaku ->
      drawText(
        text = danmaku.content,
        color = danmaku.color.copy(alpha = transparency),
        fontSize = fontSize.sp,
        topLeft = Offset(danmaku.x, danmaku.y)
      )
    }
  }
}
```

**方案B: 使用DanmakuView库**

- 集成现有的成熟弹幕库
- 配置字体大小、透明度、速度

#### 评论面板实现

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentBottomSheet(
  videoId: Long,
  onDismiss: () -> Unit
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState()
  ) {
    CommentList(videoId = videoId)
    CommentInputBar(videoId = videoId)
  }
}
```

### 后端

#### 新增API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/recover` | POST | 密保找回密码 |
| `/api/auth/question/{username}` | GET | 获取用户密保问题 |
| `/api/comments/{videoId}` | GET | 获取评论列表 |
| `/api/comments` | POST | 发送评论 |
| `/api/comments/{id}/like` | POST | 点赞评论 |
| `/api/videos/{id}/barrage` | POST | 发送弹幕 |
| `/api/videos/{id}/barrage/stream` | GET | SSE弹幕流 |

#### SSE弹幕推送

```java
@GetMapping(value = "/videos/{id}/barrage/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<Danmaku> streamDanmaku(@PathVariable Long id) {
  return danmakuService.streamDanmaku(id);
}
```

---

## 限制与边界

### 不包含的功能

1. 邮箱验证
2. 手机号验证
3. 社交账号登录（微信、QQ）
4. 第三方OAuth
5. 多密保问题选择（固定单一问题）
6. 弹幕颜色自定义（使用预设颜色）
7. 评论表情自定义（使用系统表情）

### 性能考虑

1. 弹幕渲染优化：避免过多弹幕导致卡顿（限制同屏数量）
2. 评论列表分页加载
3. 图片懒加载
4. 视频预加载策略

---

## 验收标准

### UI验收

- [ ] 首页采用白色简约风格，符合苹果设计规范
- [ ] 所有图标使用矢量图标（Material Design Icons），无emoji
- [ ] 圆角、色彩、字体符合设计规范
- [ ] 播放按钮采用渐变背景+毛玻璃效果

### 功能验收

- [ ] 全屏播放器正常播放视频
- [ ] 弹幕开关、字号、透明度控制正常工作
- [ ] 弹幕实时显示，无卡顿
- [ ] 评论面板底部弹出，不影响播放
- [ ] 评论点赞、回复、子评论功能正常
- [ ] 用户注册流程完整（用户名+密码+密保答案）
- [ ] 用户登录流程完整（用户名+密码）
- [ ] 密保找回密码流程完整

### 技术验收

- [ ] 密码BCrypt加密存储
- [ ] 密保答案BCrypt加密存储
- [ ] SSE弹幕推送正常
- [ ] 无Redis依赖（使用简单缓存）
- [ ] Android编译无错误

---

## 文件结构参考

### Android新增/修改文件

```
app/src/main/java/com/drama/app/
├── ui/
│   ├── theme/
│   │   ├── Color.kt          ← 新增颜色体系
│   │   ├── Theme.kt          ← Material3主题配置
│   │   └── Type.kt           ← 字体配置
│   ├── screens/
│   │   ├── HomeScreen.kt     ← 重构首页
│   │   ├── PlayerScreen.kt   ← 全屏播放器
│   │   ├── DanmakuOverlay.kt ← 弹幕渲染层
│   │   ├── CommentSheet.kt   ← 评论底部面板
│   │   ├── LoginScreen.kt    ← 登录页面
│   │   ├── RegisterScreen.kt ← 注册页面
│   │   └── RecoverScreen.kt  ← 找回密码页面
│   └── components/
│       ├── VideoCard.kt      ← 视频卡片组件
│       ├── CommentItem.kt    ← 评论项组件
│       └── DanmakuControl.kt ← 弹幕控制面板
├── data/
│   ├── model/
│   │   ├── User.kt           ← 用户模型
│   │   ├── Danmaku.kt        ← 弹幕模型
│   │   ├── Comment.kt        ← 评论模型
│   ├── repository/
│   │   ├── AuthRepository.kt ← 认证仓库
│   │   ├── CommentRepository.kt
│   │   ├── DanmakuRepository.kt
├── di/
│   └── AuthModule.kt         ← 认证Hilt模块
```

### 后端新增/修改文件

```
src/main/java/com/drama/backend/
├── controller/
│   ├── AuthController.java   ← 认证接口
│   ├── CommentController.java ← 评论接口
│   ├── DanmakuController.java ← 弹幕接口
├── service/
│   ├── AuthService.java
│   ├── CommentService.java
│   ├── DanmakuService.java
├── entity/
│   ├── User.java             ← 用户实体
│   ├── Comment.java          ← 评论实体
│   ├── Danmaku.java          ← 弹幕实体
├── repository/
│   ├── UserRepository.java
│   ├── CommentRepository.java
│   ├── DanmakuRepository.java
```

---

## 附录：视觉参考

### Mockup文件位置

- 首页样式: `brainstorm/content/icon-style.html`
- 播放器+弹幕: `brainstorm/content/player-barrage.html`
- 评论区: `brainstorm/content/comment-section.html`
- 用户系统: `brainstorm/content/user-auth.html`

---

**文档状态:** 已完成
**下一步:** 创建实施计划（使用writing-plans技能）