package com.drama.controller;

import com.drama.repository.CommentRepository;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import com.drama.service.CoverGenerationService;
import com.drama.util.MinioVideoSync;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Value("${admin.api.key:dev-admin-key}")
    private String adminApiKey;

    private final SeriesRepository seriesRepository;
    private final VideoRepository videoRepository;
    private final CoverGenerationService coverGenerationService;
    private final MinioVideoSync minioVideoSync;
    private final CommentRepository commentRepository;
    private final EntityManagerFactory entityManagerFactory;

    public AdminController(SeriesRepository seriesRepository,
                          VideoRepository videoRepository,
                          CoverGenerationService coverGenerationService,
                          MinioVideoSync minioVideoSync,
                          CommentRepository commentRepository,
                          EntityManagerFactory entityManagerFactory) {
        this.seriesRepository = seriesRepository;
        this.videoRepository = videoRepository;
        this.coverGenerationService = coverGenerationService;
        this.minioVideoSync = minioVideoSync;
        this.commentRepository = commentRepository;
        this.entityManagerFactory = entityManagerFactory;
    }

    /**
     * 修复视频URL编码问题（中文路径）
     */
    @PostMapping("/fix-video-urls")
    public ResponseEntity<Map<String, Object>> fixVideoUrls(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        // 简单的API密钥验证
        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized: Invalid or missing admin key");
            return ResponseEntity.status(401).body(response);
        }

        try {
            minioVideoSync.fixVideoUrls();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "视频URL已修复");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "修复失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 修复视频状态为null的问题
     */
    @PostMapping("/fix-status")
    public ResponseEntity<Map<String, Object>> fixVideoStatus() {
        Map<String, Object> response = new HashMap<>();

        videoRepository.findAll().forEach(video -> {
            if (video.getStatus() == null) {
                video.setStatus("active");
                videoRepository.save(video);
            }
        });

        response.put("success", true);
        response.put("message", "视频状态已修复");
        return ResponseEntity.ok(response);
    }

    /**
     * 管理员接口: 同步MinIO视频到数据库
     */
    @PostMapping("/sync-videos")
    public ResponseEntity<Map<String, Object>> syncVideos(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized: Invalid or missing admin key");
            return ResponseEntity.status(401).body(response);
        }

        try {
            minioVideoSync.syncVideosFromMinio();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "视频同步完成");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "视频同步失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 管理员接口: 自动生成所有缺失的封面
     */
    @PostMapping("/generate-covers")
    public ResponseEntity<Map<String, Object>> generateCovers(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        // 简单的API密钥验证 (生产环境应使用更安全的认证方式)
        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized: Invalid or missing admin key");
            return ResponseEntity.status(401).body(response);
        }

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

    /**
     * 测试接口: 手动测试封面生成
     */
    @GetMapping("/test-extract-frame")
    public ResponseEntity<Map<String, Object>> testExtractFrame(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.status(401).body(response);
        }

        Map<String, Object> response = new HashMap<>();

        try {
            // 获取第一个短剧的第1集
            var series = seriesRepository.findById(1L).orElse(null);
            if (series == null) {
                response.put("error", "Series not found");
                return ResponseEntity.ok(response);
            }

            var videos = videoRepository.findBySeriesId(1L);
            var firstEpisode = videos.stream()
                    .filter(v -> v.getEpisode() != null && v.getEpisode() == 1)
                    .findFirst()
                    .orElse(null);

            if (firstEpisode == null) {
                response.put("error", "First episode not found");
                return ResponseEntity.ok(response);
            }

            String videoUrl = firstEpisode.getVideoUrl();
            response.put("videoUrl", videoUrl);

            // 测试视频是否可访问
            try {
                var connection = java.net.URI.create(videoUrl).toURL().openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                String contentType = connection.getContentType();
                long contentLength = connection.getContentLengthLong();
                response.put("videoContentType", contentType);
                response.put("videoContentLength", contentLength);
                response.put("videoAccessible", true);
            } catch (Exception e) {
                response.put("videoAccessible", false);
                response.put("videoAccessError", e.getMessage());
            }

            // 尝试提取帧
            try {
                coverGenerationService.generateCoverForSeries(1L);
                response.put("frameExtraction", "success");

                // 重新获取series查看封面URL
                seriesRepository.findById(1L).ifPresent(s -> {
                    response.put("newCoverUrl", s.getCoverUrl());
                });
            } catch (Exception e) {
                response.put("frameExtraction", "failed");
                response.put("frameExtractionError", e.getClass().getName() + ": " + e.getMessage());

                // 获取完整的异常堆栈
                java.io.StringWriter sw = new java.io.StringWriter();
                java.io.PrintWriter pw = new java.io.PrintWriter(sw);
                e.printStackTrace(pw);
                response.put("frameExtractionStackTrace", sw.toString());
            }

        } catch (Exception e) {
            response.put("error", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 测试接口: 查看封面生成状态
     */
    @GetMapping("/test-cover-generation")
    public ResponseEntity<Map<String, Object>> testCoverGeneration(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.status(401).body(response);
        }

        Map<String, Object> response = new HashMap<>();

        // 检查所有短剧状态
        var allSeries = seriesRepository.findAll();
        response.put("totalSeries", allSeries.size());

        // 检查是否有缺少封面的短剧
        var seriesWithoutCovers = allSeries.stream()
                .filter(s -> s.getCoverUrl() == null || s.getCoverUrl().isEmpty())
                .toList();
        response.put("seriesWithoutCovers", seriesWithoutCovers.size());

        // 检查第一个短剧的第1集视频信息
        if (!seriesWithoutCovers.isEmpty()) {
            var firstSeries = seriesWithoutCovers.get(0);
            response.put("firstSeriesId", firstSeries.getId());
            response.put("firstSeriesTitle", firstSeries.getTitle());
            response.put("firstSeriesCoverUrl", firstSeries.getCoverUrl());

            var videos = videoRepository.findBySeriesId(firstSeries.getId());
            response.put("firstSeriesTotalVideos", videos.size());

            var firstEpisode = videos.stream()
                    .filter(v -> v.getEpisode() != null && v.getEpisode() == 1)
                    .findFirst()
                    .orElse(null);

            if (firstEpisode != null) {
                response.put("firstEpisodeId", firstEpisode.getId());
                response.put("firstEpisodeUrl", firstEpisode.getVideoUrl());
                response.put("firstEpisodeUrlLength", firstEpisode.getVideoUrl() != null ? firstEpisode.getVideoUrl().length() : 0);
            } else {
                response.put("firstEpisodeFound", false);
            }
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 管理员接口: 更新所有视频的真实时长
     */
    @PostMapping("/update-video-durations")
    public ResponseEntity<Map<String, Object>> updateVideoDurations(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized: Invalid or missing admin key");
            return ResponseEntity.status(401).body(response);
        }

        try {
            minioVideoSync.updateAllVideoDurations();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "视频时长更新完成");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "视频时长更新失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 检查comments表是否存在
     */
    @GetMapping("/check-comments-table")
    public ResponseEntity<Map<String, Object>> checkCommentsTable(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.status(401).body(response);
        }

        Map<String, Object> response = new HashMap<>();

        try {
            // 尝试查询评论表
            long commentCount = commentRepository.count();
            response.put("success", true);
            response.put("tableExists", true);
            response.put("commentCount", commentCount);
        } catch (Exception e) {
            response.put("success", false);
            response.put("tableExists", false);
            response.put("error", e.getMessage());
            response.put("errorType", e.getClass().getName());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取comments表结构信息
     */
    @GetMapping("/comments-table-structure")
    public ResponseEntity<Map<String, Object>> getCommentsTableStructure(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.status(401).body(response);
        }

        Map<String, Object> response = new HashMap<>();

        try {
            // 使用原生SQL查询表结构
            String sql = "DESCRIBE comments";
            jakarta.persistence.EntityManager em = entityManagerFactory.createEntityManager();
            jakarta.persistence.Query query = em.createNativeQuery(sql);
            java.util.List<?> results = query.getResultList();

            java.util.List<Map<String, Object>> columns = new java.util.ArrayList<>();
            for (Object row : results) {
                Object[] rowArray = (Object[]) row;
                Map<String, Object> columnInfo = new HashMap<>();
                columnInfo.put("field", rowArray[0]);
                columnInfo.put("type", rowArray[1]);
                columnInfo.put("null", rowArray[2]);
                columnInfo.put("key", rowArray[3]);
                columnInfo.put("default", rowArray[4]);
                columnInfo.put("extra", rowArray[5]);
                columns.add(columnInfo);
            }

            response.put("success", true);
            response.put("columns", columns);
            em.close();
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 重建comments表（删除并重新创建）
     */
    @PostMapping("/rebuild-comments-table")
    public ResponseEntity<Map<String, Object>> rebuildCommentsTable(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {

        if (adminKey == null || !adminKey.equals(adminApiKey)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.status(401).body(response);
        }

        Map<String, Object> response = new HashMap<>();

        try {
            jakarta.persistence.EntityManager em = entityManagerFactory.createEntityManager();
            em.getTransaction().begin();

            // 删除旧表
            em.createNativeQuery("DROP TABLE IF EXISTS comments").executeUpdate();

            // 根据Comment实体重新创建表
            em.createNativeQuery(
                "CREATE TABLE comments (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "video_id BIGINT NOT NULL, " +
                "user_name VARCHAR(255) NOT NULL, " +
                "content TEXT NOT NULL, " +
                "created_at DATETIME NOT NULL, " +
                "updated_at DATETIME" +
                ")"
            ).executeUpdate();

            em.getTransaction().commit();
            em.close();

            response.put("success", true);
            response.put("message", "comments表已重建");
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}