package com.drama.service.impl;

import com.drama.dto.HighlightDto;
import com.drama.entity.Highlight;
import com.drama.repository.HighlightRepository;
import com.drama.service.HighlightService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class HighlightServiceImpl implements HighlightService {

    private final HighlightRepository highlightRepository;

    public HighlightServiceImpl(HighlightRepository highlightRepository) {
        this.highlightRepository = highlightRepository;
    }

    @Override
    @Cacheable(value = "highlights", key = "#videoId")
    public Flux<HighlightDto> getHighlightsByVideoId(Long videoId) {
        return Mono.fromCallable(() -> highlightRepository.findByVideoIdOrderByTimestamp(videoId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(highlights -> Flux.fromIterable(highlights).map(this::toDto));
    }

    @Override
    @Cacheable(value = "highlights", key = "'single:' + #id")
    public Mono<HighlightDto> getHighlightById(Long id) {
        return Mono.fromCallable(() -> highlightRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optional -> optional.map(Mono::just).orElse(Mono.empty()))
                .map(this::toDto);
    }

    private HighlightDto toDto(Highlight highlight) {
        return new HighlightDto(
                highlight.getId(),
                highlight.getVideoId(),
                highlight.getTimestamp(),
                highlight.getDuration(),
                highlight.getType(),
                highlight.getTitle(),
                highlight.getDescription(),
                highlight.getInteractionType(),
                highlight.getConfig()
        );
    }
}