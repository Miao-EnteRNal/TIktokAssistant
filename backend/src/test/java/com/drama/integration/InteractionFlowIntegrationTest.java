package com.drama.integration;

import com.drama.dto.InteractionDto;
import com.drama.dto.InteractionStatsDto;
import com.drama.entity.Highlight;
import com.drama.entity.Interaction;
import com.drama.entity.Video;
import com.drama.repository.HighlightRepository;
import com.drama.repository.InteractionRepository;
import com.drama.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.Duration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class InteractionFlowIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private HighlightRepository highlightRepository;

    @Autowired
    private InteractionRepository interactionRepository;

    private Video testVideo;
    private Highlight testHighlight;

    @BeforeEach
    void setUp() {
        interactionRepository.deleteAll();
        highlightRepository.deleteAll();
        videoRepository.deleteAll();

        testVideo = new Video();
        testVideo.setSeriesId(null);
        testVideo.setEpisode(1);
        testVideo.setTitle("Test Video");
        testVideo.setVideoUrl("https://example.com/test.mp4");
        testVideo.setDuration(5000);
        testVideo.setStatus("active");
        testVideo = videoRepository.save(testVideo);

        testHighlight = new Highlight();
        testHighlight.setVideoId(testVideo.getId());
        testHighlight.setTimestamp(1000);
        testHighlight.setDuration(500);
        testHighlight.setType("interaction");
        testHighlight.setTitle("Test Highlight");
        testHighlight.setDescription("Test highlight description");
        testHighlight.setInteractionType("choice");
        testHighlight.setConfig("{\"options\":[\"A\",\"B\"]}");
        testHighlight = highlightRepository.save(testHighlight);
    }

    @Test
    void createInteraction_shouldCreateAndReturnInteraction() {
        webTestClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/interactions")
                        .queryParam("highlightId", testHighlight.getId())
                        .queryParam("userId", 1L)
                        .queryParam("type", "choice")
                        .queryParam("content", "Option A")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(InteractionDto.class)
                .value(interaction -> {
                    assert interaction.getHighlightId().equals(testHighlight.getId());
                    assert interaction.getUserId().equals(1L);
                    assert interaction.getInteractionType().equals("choice");
                    assert interaction.getContent().equals("Option A");
                });
    }

    @Test
    void createInteraction_shouldPersistInteraction() {
        webTestClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/interactions")
                        .queryParam("highlightId", testHighlight.getId())
                        .queryParam("userId", 1L)
                        .queryParam("type", "choice")
                        .queryParam("content", "Option A")
                        .build())
                .exchange()
                .expectStatus().isOk();

        long count = interactionRepository.countByHighlightId(testHighlight.getId());
        assert count == 1;
    }

    @Test
    void getInteractionCount_shouldReturnCorrectCount() {
        // Create some interactions
        Interaction interaction1 = new Interaction();
        interaction1.setHighlightId(testHighlight.getId());
        interaction1.setUserId(1L);
        interaction1.setInteractionType("choice");
        interaction1.setContent("Option A");
        interactionRepository.save(interaction1);

        Interaction interaction2 = new Interaction();
        interaction2.setHighlightId(testHighlight.getId());
        interaction2.setUserId(2L);
        interaction2.setInteractionType("choice");
        interaction2.setContent("Option B");
        interactionRepository.save(interaction2);

        webTestClient.get()
                .uri("/api/interactions/count/{highlightId}", testHighlight.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(Long.class)
                .isEqualTo(2L);
    }

    @Test
    void getInteractionCount_shouldReturnZeroWhenNoInteractions() {
        webTestClient.get()
                .uri("/api/interactions/count/{highlightId}", testHighlight.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(Long.class)
                .isEqualTo(0L);
    }

    @Test
    void streamInteractions_shouldReturnSseStream() {
        webTestClient.get()
                .uri("/api/interactions/stream/{videoId}", testVideo.getId())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/event-stream;charset=UTF-8")
                .expectBodyList(InteractionStatsDto.class)
                .value(stats -> {
                    // SSE stream may return initial stats or empty list
                    assert stats != null;
                });
    }
}