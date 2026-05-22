package com.drama.controller;

import com.drama.dto.HighlightDto;
import com.drama.service.HighlightService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Highlight resources
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api/highlights")
public class HighlightController {

    private final HighlightService highlightService;

    public HighlightController(HighlightService highlightService) {
        this.highlightService = highlightService;
    }

    /**
     * Get all highlights for a specific video
     *
     * @param videoId the video ID
     * @return Flux of HighlightDto objects
     */
    @GetMapping("/video/{videoId}")
    public Flux<HighlightDto> getHighlightsByVideo(@PathVariable Long videoId) {
        return highlightService.getHighlightsByVideoId(videoId);
    }

    /**
     * Get a highlight by ID
     *
     * @param id the highlight ID
     * @return Mono of HighlightDto
     */
    @GetMapping("/{id}")
    public Mono<HighlightDto> getHighlight(@PathVariable Long id) {
        return highlightService.getHighlightById(id);
    }
}
