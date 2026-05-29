package com.drama.controller;

import com.drama.repository.LikeRepository;
import com.drama.entity.Like;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    private final LikeRepository likeRepository;

    public LikeController(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    /**
     * Toggle like status for a video
     */
    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleLike(
            @RequestParam Long videoId,
            @RequestParam Long userId) {

        Map<String, Object> response = new HashMap<>();

        // Check if already liked
        boolean alreadyLiked = likeRepository.existsByVideoIdAndUserId(videoId, userId);

        if (alreadyLiked) {
            // Unlike - remove the like
            likeRepository.deleteByVideoIdAndUserId(videoId, userId);
            response.put("liked", false);
            response.put("message", "取消点赞");
        } else {
            // Like - add new like
            Like like = new Like(videoId, userId);
            likeRepository.save(like);
            response.put("liked", true);
            response.put("message", "点赞成功");
        }

        // Return updated count
        long count = likeRepository.countByVideoId(videoId);
        response.put("success", true);
        response.put("likeCount", count);

        return ResponseEntity.ok(response);
    }

    /**
     * Check if user has liked a video
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getLikeStatus(
            @RequestParam Long videoId,
            @RequestParam Long userId) {

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("liked", likeRepository.existsByVideoIdAndUserId(videoId, userId));
        response.put("likeCount", likeRepository.countByVideoId(videoId));

        return ResponseEntity.ok(response);
    }

    /**
     * Get like count for a video
     */
    @GetMapping("/count/{videoId}")
    public ResponseEntity<Map<String, Object>> getLikeCount(@PathVariable Long videoId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("likeCount", likeRepository.countByVideoId(videoId));

        return ResponseEntity.ok(response);
    }
}