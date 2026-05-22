package com.drama.sse;

import com.drama.dto.InteractionStatsDto;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class InteractionEventPublisher {

    private final ConcurrentHashMap<Long, Sinks.Many<InteractionStatsDto>> sinks = new ConcurrentHashMap<>();

    public Sinks.Many<InteractionStatsDto> getSink(Long videoId) {
        return sinks.computeIfAbsent(videoId,
            id -> Sinks.many().multicast().onBackpressureBuffer());
    }

    public void publishEvent(Long videoId, InteractionStatsDto stats) {
        getSink(videoId).tryEmitNext(stats);
    }

    public Flux<InteractionStatsDto> getStream(Long videoId) {
        return getSink(videoId).asFlux();
    }
}
