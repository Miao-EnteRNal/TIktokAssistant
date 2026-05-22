package com.drama.controller;

import com.drama.dto.InteractionDto;
import com.drama.dto.InteractionStatsDto;
import com.drama.sse.InteractionEventPublisher;
import com.drama.service.InteractionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Interaction resources
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

    private final InteractionService interactionService;
    private final InteractionEventPublisher eventPublisher;

    public InteractionController(InteractionService interactionService,
                                InteractionEventPublisher eventPublisher) {
        this.interactionService = interactionService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Create a new interaction
     *
     * @param highlightId the highlight ID
     * @param userId the user ID
     * @param type the interaction type
     * @param content the interaction content
     * @return Mono of created InteractionDto
     */
    @PostMapping
    public Mono<InteractionDto> createInteraction(
            @RequestParam Long highlightId,
            @RequestParam Long userId,
            @RequestParam String type,
            @RequestParam String content) {
        return interactionService.createInteraction(highlightId, userId, type, content);
    }

    /**
     * Get the interaction count for a specific highlight
     *
     * @param highlightId the highlight ID
     * @return Mono of interaction count
     */
    @GetMapping("/count/{highlightId}")
    public Mono<Long> getInteractionCount(@PathVariable Long highlightId) {
        return interactionService.getInteractionCount(highlightId);
    }

    /**
     * Stream interaction events via Server-Sent Events (SSE)
     *
     * @param videoId the video ID
     * @return Flux of InteractionStatsDto
     */
    @GetMapping(value = "/stream/{videoId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<InteractionStatsDto> streamInteractions(@PathVariable Long videoId) {
        return eventPublisher.getStream(videoId);
    }
}
