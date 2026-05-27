# 短剧分类展示功能设计文档

> **日期:** 2026-05-27  
> **状态:** 待审核

## 目标

将Android客户端的视频展示从"平铺所有视频"改造为"按短剧分类展示"，用户先看到短剧列表，点击某部短剧后再查看该短剧的所有集数，并支持自动生成视频封面。

## 用户流程

```
首页（短剧列表）
    ↓ 点击某部短剧
短剧详情页（集数列表）
    ↓ 点击某一集
视频详情页（半屏播放 + 短剧信息 + 评论区）
    ↓ 点击全屏按钮
全屏播放器
```

---

## 架构设计

### 整体架构

采用四层导航结构：

1. **HomeScreen** - 展示所有短剧（网格卡片布局）
2. **SeriesDetailScreen** - 展示某部短剧的所有集数（简洁选集布局）
3. **VideoDetailScreen** - 视频详情页（半屏播放器 + 短剧信息 + 评论区）
4. **FullPlayerScreen** - 全屏视频播放（已有，用户主动进入）

### 数据流

```
Android App
    ↓ GET /api/series
后端 SeriesController
    ↓ 查询
MySQL series 表
    ↓ 返回短剧列表

用户点击某部短剧
    ↓ GET /api/series/{id}/videos
后端 SeriesController
    ↓ 查询
MySQL videos 表 (WHERE seriesId = ?)
    ↓ 返回该短剧的所有集数
```

---

## 数据模型

### Series（短剧）表

已存在的表结构，添加封面字段：

```sql
ALTER TABLE series ADD COLUMN cover_url VARCHAR(500);
```

字段说明：
- `id`: 主键
- `title`: 短剧名称（如："天下第一纨绔"）
- `cover_url`: 封面图片URL
- `total_episodes`: 总集数
- `status`: 状态（ongoing/completed）
- `created_at`: 创建时间
- `updated_at`: 更新时间

### Video（视频）表

已存在的表结构，字段：
- `id`: 主键
- `series_id`: 所属短剧ID
- `episode`: 集数编号
- `title`: 视频标题
- `video_url`: 视频文件URL
- `duration`: 时长（秒）
- `status`: 状态（active/inactive）
- `created_at`: 创建时间

---

## API设计

### 1. 获取短剧列表

**请求：**
```
GET /api/series
```

**响应：**
```json
[
  {
    "id": 1,
    "title": "十八岁太奶奶驾到，重整家族荣耀第三部",
    "coverUrl": "http://114.55.66.20:9000/drama-videos/covers/series_1.jpg",
    "totalEpisodes": 5,
    "status": "ongoing",
    "createdAt": "2026-05-27T09:44:03"
  }
]
```

### 2. 获取某部短剧的所有集数

**请求：**
```
GET /api/series/{seriesId}/videos
```

**响应：**
```json
[
  {
    "id": 1,
    "seriesId": 1,
    "episode": 1,
    "title": "十八岁太奶奶驾到，重整家族荣耀第三部 - 第1集",
    "videoUrl": "http://114.55.66.20:9000/drama-videos/videos/xxx/第1集.mp4",
    "duration": 120,
    "status": "active"
  }
]
```

### 3. 上传/更换短剧封面

**请求：**
```
POST /api/series/{seriesId}/cover
Content-Type: multipart/form-data

参数：
- file: 封面图片文件
```

**响应：**
```json
{
  "success": true,
  "message": "封面上传成功",
  "coverUrl": "http://114.55.66.20:9000/drama-videos/covers/series_1.jpg"
}
```

### 4. 自动生成封面（内部接口）

**请求：**
```
POST /api/admin/generate-covers
```

**响应：**
```json
{
  "success": true,
  "message": "封面生成完成",
  "generated": 3
}
```

---

## 前端页面设计

### 1. HomeScreen（短剧列表页）

**布局：** 网格卡片布局（2列）

**组件结构：**
```
Scaffold
  TopAppBar（标题：剧说）
    SearchIcon（右上角）
    PersonIcon（个人中心）
  
  LazyVerticalGrid（columns = 2）
    SeriesCard（每个卡片）
      - 封面图（ AspectRatio = 2/3）
      - 短剧名称
      - 集数信息
```

**交互：**
- 点击卡片 → 导航到 SeriesDetailScreen(seriesId)

### 2. SeriesDetailScreen（短剧详情页）

**布局：** 简洁选集布局

**组件结构：**
```
Scaffold
  TopAppBar（标题：短剧名称 + 返回按钮）
  
  Column
    - 顶部大封面（高度 200dp，横幅样式）
    - 短剧信息（名称 + 总集数）
    - 选集标题："选集播放"
    - FlowRow（集数按钮网格）
        EpisodeButton（每个按钮）
          - 集数编号（第1集、第2集...）
          - 点击 → 导航到播放器
```

**交互：**
- 点击集数按钮 → 导航到 VideoDetailScreen(videoId, seriesId)

### 3. VideoDetailScreen（视频详情页）

**布局：** 半屏播放器 + 信息流（类似B站播放页）

**组件结构：**
```
Scaffold
  TopAppBar（标题：短剧名称 - 第X集 + 返回按钮）
  
  Column
    - 半屏播放器（ExoPlayer，高度约 240dp）
      - 视频播放画面
      - 全屏按钮（右上角图标）
    
    - 短剧基础信息卡片
      - 短剧名称
      - 集数信息（第1集/共5集）
      - 简介/描述（可选）
      - 选集按钮（快速切换集数）
    
    - 评论区（CommentSection，已有组件）
      - 评论列表
      - 发送评论输入框
```

**交互：**
- 点击全屏按钮 → 导航到 FullPlayerScreen(videoId)
- 点击选集按钮 → 弹出集数选择对话框
- 在评论区可以查看/发送评论

**备注：**
- 播放器半屏显示，用户可以边看边浏览评论区
- 类似B站或爱奇艺的播放页体验

---

## 视频封面生成方案

### 方案：从第1集抽取帧

**实现方式：**

后端使用 FFmpeg 或 JavaCV 从视频第1集的第5秒位置抽取一帧作为封面。

**技术选型：**

使用 **JavaCV**（FFmpeg的Java封装）或调用命令行 FFmpeg。

**实现步骤：**

1. 用户上传视频时，标记第1集（episode=1）
2. 后端检测到第1集上传完成
3. 触发封面生成任务：
   - 下载视频第1集
   - 在第5秒位置抽取一帧（如第5秒没有，取开头帧）
   - 缩放为标准封面尺寸（如 480x720）
   - 上传到 MinIO 的 `covers/` 文件夹
   - 更新 series 表的 cover_url 字段

**备选方案（简化版）：**

如果 FFmpeg 部署复杂，可以：
1. 使用 Android 端在上传视频时生成缩略图并上传
2. 或者让用户手动上传封面（已有API）

---

## 实现步骤

### 阶段1：后端改造

1. 数据库添加 `series.cover_url` 字段
2. SeriesController 添加新接口：
   - GET `/api/series` - 获取所有短剧
   - GET `/api/series/{id}/videos` - 获取某部短剧的集数
   - POST `/api/series/{id}/cover` - 上传封面
3. 封面自动生成功能（可选，可延后实现）

### 阶段2：Android前端改造

1. 创建 SeriesDto 数据类
2. 添加 SeriesApi 接口定义
3. 创建 SeriesRepository 和 GetSeriesUseCase
4. 修改 HomeScreen：
   - 从显示 videos 改为显示 series
   - 使用网格卡片布局
5. 创建 SeriesDetailScreen：
   - 接收 seriesId 参数
   - 加载该短剧的所有集数
   - 使用简洁选集布局
6. 导航逻辑调整：
   - HomeScreen → SeriesDetailScreen → FullPlayerScreen

### 阶段3：封面生成（可选）

1. 集成 FFmpeg/JavaCV
2. 实现视频帧抽取功能
3. 在视频上传完成后自动生成封面
4. 提供手动上传封面接口

---

## 技术要点

### 封面存储路径

```
MinIO Bucket: drama-videos
├── videos/
│   ├── 十八岁太奶奶驾到，重整家族荣耀第三部/
│   │   ├── 第1集.mp4
│   │   └── 第2集.mp4
│   └── 其他短剧/
├── covers/
│   ├── series_1.jpg
│   └── series_2.jpg
└── avatars/
```

### 封面尺寸规范

- 短剧封面：480x720（2:3比例，竖屏）
- 集数缩略图：不生成（用户选择简洁布局）

### 性能优化

- 封面图片压缩为 JPEG，质量 80%
- MinIO 启用 CDN 加速（可选）
- Android 使用 Coil 异步加载图片

---

## 成功标准

1. ✅ 首页显示所有短剧（网格卡片布局）
2. ✅ 点击短剧进入详情页，显示所有集数
3. ✅ 点击集数按钮跳转到播放器
4. ✅ 短剧有封面图显示
5. ✅ 支持手动上传/更换封面

---

## 风险与备选方案

### 风险1：封面自动生成失败

**备选方案：**
- 提供默认占位封面图
- 用户手动上传封面

### 风险2：FFmpeg部署复杂

**备选方案：**
- 暂时不实现自动生成
- 只提供手动上传封面接口
- 用户上传视频时在Android端生成缩略图

---

## 附录：已有资源

### 已有的代码文件

- `SeriesController.java` - 已创建，提供基础API
- `Series.java` - 实体类，需添加 coverUrl 字段
- `VideoController.java` - 视频接口
- `HomeScreen.kt` - 需重构
- `FullPlayerScreen.kt` - 已有，无需修改

### MinIO配置

- Endpoint: `http://114.55.66.20:9000`
- Bucket: `drama-videos`
- 公开访问权限已配置
