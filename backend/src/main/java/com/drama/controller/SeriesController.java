package com.drama.controller;

import com.drama.dto.VideoDto;
import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/series")
public class SeriesController {

    private final SeriesRepository seriesRepository;
    private final VideoRepository videoRepository;

    public SeriesController(SeriesRepository seriesRepository, VideoRepository videoRepository) {
        this.seriesRepository = seriesRepository;
        this.videoRepository = videoRepository;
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
        // Handle null duration safely - default to 0 if null
        dto.setDuration(video.getDuration() != null ? video.getDuration() : 0);
        // Handle null status safely - default to "unknown" if null
        dto.setStatus(video.getStatus() != null ? video.getStatus() : "unknown");
        dto.setCreatedAt(video.getCreatedAt());
        return dto;
    }
}
