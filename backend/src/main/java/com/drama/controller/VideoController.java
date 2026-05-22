package com.drama.controller;

import com.drama.dto.VideoDto;
import com.drama.service.VideoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Video resources
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    /**
     * Get all videos
     *
     * @return Flux of all VideoDto objects
     */
    @GetMapping
    public Flux<VideoDto> getAllVideos() {
        return videoService.getAllVideos();
    }

    /**
     * Get a video by ID
     *
     * @param id the video ID
     * @return Mono of VideoDto
     */
    @GetMapping("/{id}")
    public Mono<VideoDto> getVideo(@PathVariable Long id) {
        return videoService.getVideoById(id);
    }

    /**
     * Get all videos for a specific series
     *
     * @param seriesId the series ID
     * @return Flux of VideoDto objects
     */
    @GetMapping("/series/{seriesId}")
    public Flux<VideoDto> getVideosBySeries(@PathVariable Long seriesId) {
        return videoService.getVideosBySeriesId(seriesId);
    }
}
