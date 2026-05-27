package com.drama.service.impl;

import com.drama.dto.VideoDto;
import com.drama.entity.Video;
import com.drama.repository.VideoRepository;
import com.drama.service.VideoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
public class VideoServiceImpl implements VideoService {

    private final VideoRepository videoRepository;

    public VideoServiceImpl(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    @Override
    public Flux<VideoDto> getAllVideos() {
        return Mono.fromCallable(() -> videoRepository.findAll())
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(videos -> Flux.fromIterable(videos).map(this::toDto));
    }

    @Override
    public Mono<VideoDto> getVideoById(Long id) {
        return Mono.fromCallable(() -> videoRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optional -> optional.map(Mono::just).orElse(Mono.empty()))
                .map(this::toDto);
    }

    @Override
    public Flux<VideoDto> getVideosBySeriesId(Long seriesId) {
        return Mono.fromCallable(() -> videoRepository.findBySeriesId(seriesId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(videos -> Flux.fromIterable(videos).map(this::toDto));
    }

    @Override
    public Flux<VideoDto> searchVideos(String keyword) {
        return Mono.fromCallable(() -> videoRepository.findByTitleContainingIgnoreCase(keyword))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(videos -> Flux.fromIterable(videos).map(this::toDto));
    }

    private VideoDto toDto(Video video) {
        return new VideoDto(
                video.getId(),
                video.getSeriesId(),
                video.getEpisode(),
                video.getTitle(),
                video.getVideoUrl(),
                video.getDuration() != null ? video.getDuration() : 0L,
                video.getStatus() != null ? video.getStatus() : "unknown",
                video.getCreatedAt()
        );
    }
}