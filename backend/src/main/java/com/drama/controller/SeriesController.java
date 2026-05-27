package com.drama.controller;

import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<List<Video>> getSeriesVideos(@PathVariable Long id) {
        List<Video> videos = videoRepository.findBySeriesId(id);
        return ResponseEntity.ok(videos);
    }
}
