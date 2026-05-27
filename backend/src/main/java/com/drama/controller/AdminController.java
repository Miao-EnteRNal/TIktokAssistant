package com.drama.controller;

import com.drama.repository.VideoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final VideoRepository videoRepository;

    public AdminController(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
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
}