package com.drama.service.impl;

import com.drama.dto.VideoDto;
import com.drama.entity.Video;
import com.drama.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceImplTest {

    @Mock
    private VideoRepository videoRepository;

    private VideoServiceImpl videoService;

    @BeforeEach
    void setUp() {
        videoService = new VideoServiceImpl(videoRepository);
    }

    @Test
    void getAllVideos_shouldReturnFluxOfVideoDtos() {
        // Arrange
        Video video1 = new Video();
        video1.setId(1L);
        video1.setSeriesId(100L);
        video1.setEpisode(1);
        video1.setTitle("Episode 1");
        video1.setVideoUrl("https://example.com/video1.mp4");
        video1.setDuration(3600);
        video1.setStatus("active");
        video1.setCreatedAt(LocalDateTime.now());

        Video video2 = new Video();
        video2.setId(2L);
        video2.setSeriesId(100L);
        video2.setEpisode(2);
        video2.setTitle("Episode 2");
        video2.setVideoUrl("https://example.com/video2.mp4");
        video2.setDuration(7200);
        video2.setStatus("active");
        video2.setCreatedAt(LocalDateTime.now());

        List<Video> videos = Arrays.asList(video1, video2);
        when(videoRepository.findAll()).thenReturn(videos);

        // Act
        var result = videoService.getAllVideos();

        // Assert
        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.getId().equals(1L) && dto.getTitle().equals("Episode 1"))
                .expectNextMatches(dto -> dto.getId().equals(2L) && dto.getTitle().equals("Episode 2"))
                .verifyComplete();

        verify(videoRepository, times(1)).findAll();
    }

    @Test
    void getVideoById_shouldReturnMonoOfVideoDto() {
        // Arrange
        Long videoId = 1L;
        Video video = new Video();
        video.setId(videoId);
        video.setSeriesId(100L);
        video.setEpisode(1);
        video.setTitle("Episode 1");
        video.setVideoUrl("https://example.com/video1.mp4");
        video.setDuration(3600);
        video.setStatus("active");
        video.setCreatedAt(LocalDateTime.now());

        when(videoRepository.findById(videoId)).thenReturn(java.util.Optional.of(video));

        // Act
        var result = videoService.getVideoById(videoId);

        // Assert
        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.getId().equals(videoId) && dto.getTitle().equals("Episode 1"))
                .verifyComplete();

        verify(videoRepository, times(1)).findById(videoId);
    }

    @Test
    void getVideoById_whenNotFound_shouldReturnEmptyMono() {
        // Arrange
        Long videoId = 999L;
        when(videoRepository.findById(videoId)).thenReturn(java.util.Optional.empty());

        // Act
        var result = videoService.getVideoById(videoId);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        verify(videoRepository, times(1)).findById(videoId);
    }

    @Test
    void getVideosBySeriesId_shouldReturnFluxOfVideoDtos() {
        // Arrange
        Long seriesId = 100L;
        Video video1 = new Video();
        video1.setId(1L);
        video1.setSeriesId(seriesId);
        video1.setEpisode(1);
        video1.setTitle("Episode 1");
        video1.setVideoUrl("https://example.com/video1.mp4");
        video1.setDuration(3600);
        video1.setStatus("active");
        video1.setCreatedAt(LocalDateTime.now());

        Video video2 = new Video();
        video2.setId(2L);
        video2.setSeriesId(seriesId);
        video2.setEpisode(2);
        video2.setTitle("Episode 2");
        video2.setVideoUrl("https://example.com/video2.mp4");
        video2.setDuration(7200);
        video2.setStatus("active");
        video2.setCreatedAt(LocalDateTime.now());

        List<Video> videos = Arrays.asList(video1, video2);
        when(videoRepository.findBySeriesId(seriesId)).thenReturn(videos);

        // Act
        var result = videoService.getVideosBySeriesId(seriesId);

        // Assert
        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.getId().equals(1L) && dto.getSeriesId().equals(seriesId))
                .expectNextMatches(dto -> dto.getId().equals(2L) && dto.getSeriesId().equals(seriesId))
                .verifyComplete();

        verify(videoRepository, times(1)).findBySeriesId(seriesId);
    }
}