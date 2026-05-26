package com.drama.controller;

import com.drama.dto.VideoDto;
import com.drama.service.VideoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Video resources
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api")
public class VideoController {

    private final VideoService videoService;

    @Value("${upload.path:uploads}")
    private String uploadPath;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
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
     * Upload a video file
     *
     * @param file the video file to upload
     * @return ResponseEntity with the video URL
     */
    @PostMapping("/videos/upload")
    public ResponseEntity<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
            }

            // Create uploads/videos directory if it doesn't exist
            Path videosDir = Paths.get(uploadPath, "videos");
            if (!Files.exists(videosDir)) {
                Files.createDirectories(videosDir);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String uniqueFilename = UUID.randomUUID().toString() + extension;

            // Save file
            Path filePath = videosDir.resolve(uniqueFilename);
            file.transferTo(filePath.toFile());

            // Return the accessible URL
            String videoUrl = "/uploads/videos/" + uniqueFilename;
            Map<String, String> response = new HashMap<>();
            response.put("url", videoUrl);
            response.put("filename", uniqueFilename);
            response.put("originalFilename", originalFilename);
            response.put("size", String.valueOf(file.getSize()));

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to upload video: " + e.getMessage()));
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
