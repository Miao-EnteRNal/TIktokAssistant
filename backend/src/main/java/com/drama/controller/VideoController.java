package com.drama.controller;

import com.drama.dto.VideoDto;
import com.drama.service.MinioService;
import com.drama.service.VideoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for Video resources
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api")
public class VideoController {

    private final VideoService videoService;
    private final MinioService minioService;

    public VideoController(VideoService videoService, MinioService minioService) {
        this.videoService = videoService;
        this.minioService = minioService;
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("OK");
    }

    /**
     * Get all videos
     *
     * @return Flux of all VideoDto objects
     */
    @GetMapping("/videos")
    public Flux<VideoDto> getAllVideos() {
        return videoService.getAllVideos();
    }

    /**
     * Get a video by ID
     *
     * @param id the video ID
     * @return Mono of VideoDto
     */
    @GetMapping("/videos/{id}")
    public Mono<VideoDto> getVideo(@PathVariable Long id) {
        return videoService.getVideoById(id);
    }

    /**
     * Get all videos for a specific series
     *
     * @param seriesId the series ID
     * @return Flux of VideoDto objects
     */
    @GetMapping("/videos/series/{seriesId}")
    public Flux<VideoDto> getVideosBySeries(@PathVariable Long seriesId) {
        return videoService.getVideosBySeriesId(seriesId);
    }

    /**
     * Upload a video file to MinIO
     *
     * @param file the video file to upload
     * @return ResponseEntity with the video URL
     */
    @PostMapping("/videos/upload")
    public ResponseEntity<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "文件为空"));
            }

            // Upload to MinIO
            String videoUrl = minioService.uploadVideo(file);

            Map<String, String> response = new HashMap<>();
            response.put("url", videoUrl);
            response.put("filename", videoUrl.substring(videoUrl.lastIndexOf("/") + 1));
            response.put("originalFilename", file.getOriginalFilename());
            response.put("size", String.valueOf(file.getSize()));
            response.put("message", "视频上传成功");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "视频上传失败: " + e.getMessage()));
        }
    }

    /**
     * Search videos by keyword
     *
     * @param keyword the search keyword
     * @return Flux of VideoDto objects matching the keyword
     */
    @GetMapping("/videos/search")
    public Flux<VideoDto> searchVideos(@RequestParam("keyword") String keyword) {
        return videoService.searchVideos(keyword);
    }
}
