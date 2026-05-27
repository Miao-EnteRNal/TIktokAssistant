package com.drama.controller;

import com.drama.repository.VideoRepository;
import com.drama.service.CoverGenerationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final VideoRepository videoRepository;
    private final CoverGenerationService coverGenerationService;

    public AdminController(VideoRepository videoRepository, CoverGenerationService coverGenerationService) {
        this.videoRepository = videoRepository;
        this.coverGenerationService = coverGenerationService;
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
}