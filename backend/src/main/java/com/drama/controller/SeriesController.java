package com.drama.controller;

import com.drama.entity.Series;
import com.drama.repository.SeriesRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/series")
public class SeriesController {

    private final SeriesRepository seriesRepository;

    public SeriesController(SeriesRepository seriesRepository) {
        this.seriesRepository = seriesRepository;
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
}
