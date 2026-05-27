package com.drama.controller;

import com.drama.dto.VideoDto;
import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import com.drama.service.MinioService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/series")
public class SeriesController {

    private final SeriesRepository seriesRepository;
    private final VideoRepository videoRepository;
    private final MinioService minioService;

    public SeriesController(SeriesRepository seriesRepository, VideoRepository videoRepository, MinioService minioService) {
        this.seriesRepository = seriesRepository;
        this.videoRepository = videoRepository;
        this.minioService = minioService;
    }

    /**
     * 获取所有短剧列表
     */
    @GetMapping
    public ResponseEntity<List<Series>> getAllSeries() {
        List<Series> series = seriesRepository.findAll();
        return ResponseEntity.ok(series);
    }

    /**
     * 获取单个短剧详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Series> getSeries(@PathVariable Long id) {
        return seriesRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 获取某部短剧的所有集数
     */
    @GetMapping("/{id}/videos")
    public ResponseEntity<List<VideoDto>> getSeriesVideos(@PathVariable Long id) {
        // 验证短剧是否存在
        if (!seriesRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        List<Video> videos = videoRepository.findBySeriesId(id);
        List<VideoDto> videoDtos = videos.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(videoDtos);
    }

    private VideoDto convertToDto(Video video) {
        VideoDto dto = new VideoDto();
        dto.setId(video.getId());
        dto.setSeriesId(video.getSeriesId());
        dto.setEpisode(video.getEpisode());
        dto.setTitle(video.getTitle());
        dto.setVideoUrl(video.getVideoUrl());
        // Handle null duration safely - default to 0L if null
        dto.setDuration(video.getDuration() != null ? video.getDuration() : 0L);
        // Handle null status safely - default to "unknown" if null
        dto.setStatus(video.getStatus() != null ? video.getStatus() : "unknown");
        dto.setCreatedAt(video.getCreatedAt());
        return dto;
    }

    /**
     * 上传/更换短剧封面
     */
    @PostMapping(value = "/{id}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadCover(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        // 验证文件不能为空
        if (file.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件不能为空");
            return ResponseEntity.badRequest().body(response);
        }

        // 验证文件类型必须为图片
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "只能上传图片文件");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            // 验证短剧是否存在
            Series series = seriesRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("短剧不存在"));

            // 删除旧封面（如果存在）
            if (series.getCoverUrl() != null && !series.getCoverUrl().isEmpty()) {
                try {
                    minioService.deleteFile(series.getCoverUrl());
                } catch (Exception e) {
                    // 记录警告但不影响上传
                    System.err.println("Warning: Failed to delete old cover: " + e.getMessage());
                }
            }

            // 上传封面到MinIO
            String coverUrl = minioService.uploadFile(file, "covers/series_" + id);

            // 更新数据库
            series.setCoverUrl(coverUrl);
            seriesRepository.save(series);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "封面上传成功");
            response.put("coverUrl", coverUrl);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "封面上传失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
