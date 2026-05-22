package com.drama.service.impl;

import com.drama.dto.InteractionDto;
import com.drama.dto.InteractionStatsDto;
import com.drama.entity.Interaction;
import com.drama.repository.InteractionRepository;
import com.drama.service.InteractionService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
public class InteractionServiceImpl implements InteractionService {

    private final InteractionRepository interactionRepository;

    public InteractionServiceImpl(InteractionRepository interactionRepository) {
        this.interactionRepository = interactionRepository;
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
                .map(this::toDto);
    }

    @Override
    public Flux<InteractionStatsDto> streamInteractionEvents(Long videoId) {
        // Will implement SSE later
        return Flux.empty();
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