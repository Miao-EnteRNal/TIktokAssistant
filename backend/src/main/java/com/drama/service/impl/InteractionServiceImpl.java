package com.drama.service.impl;

import com.drama.dto.InteractionDto;
import com.drama.dto.InteractionStatsDto;
import com.drama.entity.Interaction;
import com.drama.repository.HighlightRepository;
import com.drama.repository.InteractionRepository;
import com.drama.service.InteractionService;
import com.drama.sse.InteractionEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
public class InteractionServiceImpl implements InteractionService {

    private final InteractionRepository interactionRepository;
    private final HighlightRepository highlightRepository;
    private final InteractionEventPublisher eventPublisher;

    public InteractionServiceImpl(InteractionRepository interactionRepository,
                                  HighlightRepository highlightRepository,
                                  InteractionEventPublisher eventPublisher) {
        this.interactionRepository = interactionRepository;
        this.highlightRepository = highlightRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Mono<InteractionDto> createInteraction(Long highlightId, Long userId, String type, String content) {
        return Mono.fromCallable(() -> {
                    Interaction interaction = new Interaction();
                    interaction.setHighlightId(highlightId);
                    interaction.setUserId(userId);
                    interaction.setInteractionType(type);
                    interaction.setContent(content);
                    return interactionRepository.save(interaction);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .map(this::toDto)
                .doOnNext(dto -> publishInteractionEvent(highlightId, type));
    }

    private void publishInteractionEvent(Long highlightId, String type) {
        Long count = interactionRepository.countByHighlightId(highlightId);
        Long videoId = highlightRepository.findById(highlightId)
                .map(h -> h.getVideoId())
                .orElse(null);
        if (videoId != null) {
            InteractionStatsDto statsDto = new InteractionStatsDto(highlightId, type, count);
            eventPublisher.publishEvent(videoId, statsDto);
        }
    }

    @Override
    public Flux<InteractionStatsDto> streamInteractionEvents(Long videoId) {
        return eventPublisher.getStream(videoId);
    }

    @Override
    public Mono<Long> getInteractionCount(Long highlightId) {
        return Mono.fromCallable(() -> interactionRepository.countByHighlightId(highlightId))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private InteractionDto toDto(Interaction interaction) {
        return new InteractionDto(
                interaction.getId(),
                interaction.getHighlightId(),
                interaction.getUserId(),
                interaction.getInteractionType(),
                interaction.getContent(),
                interaction.getCreatedAt()
        );
    }
}
