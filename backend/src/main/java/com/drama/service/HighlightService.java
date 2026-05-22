package com.drama.service;

import com.drama.dto.HighlightDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface HighlightService {

    Flux<HighlightDto> getHighlightsByVideoId(Long videoId);

    Mono<HighlightDto> getHighlightById(Long id);
}