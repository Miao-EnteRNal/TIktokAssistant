package com.drama.integration;

import com.drama.dto.VideoDto;
import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.util.Arrays;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class VideoFlowIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private SeriesRepository seriesRepository;

    @Autowired
    private VideoRepository videoRepository;

    private Series testSeries;
    private Video testVideo1;
    private Video testVideo2;

    @BeforeEach
    void setUp() {
        videoRepository.deleteAll();
        seriesRepository.deleteAll();

        testSeries = new Series();
        testSeries.setTitle("Test Series");
        testSeries.setCoverUrl("https://example.com/cover.jpg");
        testSeries.setDescription("Test series description");
        testSeries.setTotalEpisodes(2);
        testSeries.setStatus("active");
        testSeries = seriesRepository.save(testSeries);

        testVideo1 = new Video();
        testVideo1.setSeriesId(testSeries.getId());
        testVideo1.setEpisode(1);
        testVideo1.setTitle("Episode 1");
        testVideo1.setVideoUrl("https://example.com/video1.mp4");
        testVideo1.setDuration(3000);
        testVideo1.setStatus("active");
        testVideo1 = videoRepository.save(testVideo1);

        testVideo2 = new Video();
        testVideo2.setSeriesId(testSeries.getId());
        testVideo2.setEpisode(2);
        testVideo2.setTitle("Episode 2");
        testVideo2.setVideoUrl("https://example.com/video2.mp4");
        testVideo2.setDuration(3500);
        testVideo2.setStatus("active");
        testVideo2 = videoRepository.save(testVideo2);
    }

    @Test
    void getAllVideos_shouldReturnAllVideos() {
        webTestClient.get()
                .uri("/api/videos")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(VideoDto.class)
                .hasSize(2)
                .value(videos -> {
                    assert videos.stream().anyMatch(v -> v.getTitle().equals("Episode 1"));
                    assert videos.stream().anyMatch(v -> v.getTitle().equals("Episode 2"));
                });
    }

    @Test
    void getVideoById_shouldReturnVideoDetails() {
        webTestClient.get()
                .uri("/api/videos/{id}", testVideo1.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(VideoDto.class)
                .value(video -> {
                    assert video.getId().equals(testVideo1.getId());
                    assert video.getTitle().equals("Episode 1");
                    assert video.getSeriesId().equals(testSeries.getId());
                    assert video.getEpisode().equals(1);
                    assert video.getDuration().equals(3000);
                    assert video.getStatus().equals("active");
                });
    }

    @Test
    void getVideoById_shouldReturnEmptyWhenNotFound() {
        webTestClient.get()
                .uri("/api/videos/{id}", 999L)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .isEmpty();
    }

    @Test
    void getVideosBySeriesId_shouldReturnVideosForSeries() {
        webTestClient.get()
                .uri("/api/videos/series/{seriesId}", testSeries.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(VideoDto.class)
                .hasSize(2)
                .value(videos -> {
                    assert videos.stream().allMatch(v -> v.getSeriesId().equals(testSeries.getId()));
                    assert videos.stream().anyMatch(v -> v.getTitle().equals("Episode 1"));
                    assert videos.stream().anyMatch(v -> v.getTitle().equals("Episode 2"));
                });
    }

    @Test
    void getVideosBySeriesId_shouldReturnEmptyWhenSeriesHasNoVideos() {
        Series emptySeries = new Series();
        emptySeries.setTitle("Empty Series");
        emptySeries.setCoverUrl("https://example.com/empty.jpg");
        emptySeries.setDescription("Empty series");
        emptySeries.setTotalEpisodes(0);
        emptySeries.setStatus("active");
        emptySeries = seriesRepository.save(emptySeries);

        webTestClient.get()
                .uri("/api/videos/series/{seriesId}", emptySeries.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(VideoDto.class)
                .hasSize(0);
    }
}