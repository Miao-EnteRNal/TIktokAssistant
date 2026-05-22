package com.drama.controller;

import com.drama.dto.VideoDto;
import com.drama.service.VideoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;

@WebFluxTest(VideoController.class)
class VideoControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private VideoService videoService;

    @Test
    void getAllVideos_shouldReturnListOfVideos() {
        // Arrange
        VideoDto video1 = new VideoDto(1L, 100L, 1, "Episode 1",
                "https://example.com/video1.mp4", 3600, "active", LocalDateTime.now());
        VideoDto video2 = new VideoDto(2L, 100L, 2, "Episode 2",
                "https://example.com/video2.mp4", 7200, "active", LocalDateTime.now());

        when(videoService.getAllVideos()).thenReturn(Flux.just(video1, video2));

        // Act & Assert
        webTestClient.get()
                .uri("/api/videos")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(VideoDto.class)
                .hasSize(2)
                .contains(video1, video2);
    }

    @Test
    void getVideoById_shouldReturnSingleVideo() {
        // Arrange
        Long videoId = 1L;
        VideoDto video = new VideoDto(videoId, 100L, 1, "Episode 1",
                "https://example.com/video1.mp4", 3600, "active", LocalDateTime.now());

        when(videoService.getVideoById(videoId)).thenReturn(Mono.just(video));

        // Act & Assert
        webTestClient.get()
                .uri("/api/videos/{id}", videoId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(VideoDto.class)
                .isEqualTo(video);
    }

    @Test
    void getVideosBySeries_shouldReturnListOfVideos() {
        // Arrange
        Long seriesId = 100L;
        VideoDto video1 = new VideoDto(1L, seriesId, 1, "Episode 1",
                "https://example.com/video1.mp4", 3600, "active", LocalDateTime.now());
        VideoDto video2 = new VideoDto(2L, seriesId, 2, "Episode 2",
                "https://example.com/video2.mp4", 7200, "active", LocalDateTime.now());

        when(videoService.getVideosBySeriesId(seriesId)).thenReturn(Flux.just(video1, video2));

        // Act & Assert
        webTestClient.get()
                .uri("/api/videos/series/{seriesId}", seriesId)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(VideoDto.class)
                .hasSize(2)
                .contains(video1, video2);
    }
}
