package com.drama.service;

import com.drama.dto.InteractionDto;
import com.drama.dto.InteractionStatsDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface InteractionService {

    Mono<InteractionDto> createInteraction(Long highlightId, Long userId, String type, String content);

    Flux<InteractionStatsDto> streamInteractionEvents(Long videoId);

    Mono<Long> getInteractionCount(Long highlightId);
}