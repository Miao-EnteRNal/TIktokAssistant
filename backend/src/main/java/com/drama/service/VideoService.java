package com.drama.service;

import com.drama.dto.VideoDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface VideoService {

    Flux<VideoDto> getAllVideos();

    Mono<VideoDto> getVideoById(Long id);

    Flux<VideoDto> getVideosBySeriesId(Long seriesId);

    Flux<VideoDto> searchVideos(String keyword);
}