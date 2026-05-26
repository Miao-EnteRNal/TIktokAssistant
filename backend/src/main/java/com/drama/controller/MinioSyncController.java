package com.drama.controller;

import com.drama.util.MinioVideoSync;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * MinIO同步控制器
 */
@RestController
@RequestMapping("/api/admin")
public class MinioSyncController {

    private final MinioVideoSync minioVideoSync;

    public MinioSyncController(MinioVideoSync minioVideoSync) {
        this.minioVideoSync = minioVideoSync;
    }

    /**
     * 同步MinIO视频到数据库
     */
    @PostMapping("/sync-videos")
    public ResponseEntity<Map<String, Object>> syncVideos() {
        try {
            minioVideoSync.syncVideosFromMinio();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "视频同步完成");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}