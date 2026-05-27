package com.drama.controller;

import com.drama.repository.VideoRepository;
import com.drama.service.CoverGenerationService;
import com.drama.util.MinioVideoSync;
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

    private final VideoRepository videoRepository;
    private final CoverGenerationService coverGenerationService;
    private final MinioVideoSync minioVideoSync;

    public AdminController(VideoRepository videoRepository,
                          CoverGenerationService coverGenerationService,
                          MinioVideoSync minioVideoSync) {
        this.videoRepository = videoRepository;
        this.coverGenerationService = coverGenerationService;
        this.minioVideoSync = minioVideoSync;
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
}