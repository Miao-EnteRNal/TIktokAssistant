package com.drama.controller;

import com.drama.dto.HighlightDto;
import com.drama.service.HighlightService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

@WebFluxTest(HighlightController.class)
class HighlightControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private HighlightService highlightService;

    @Test
    void getHighlightsByVideoId_shouldReturnListOfHighlights() {
        // Arrange
        Long videoId = 1L;
        HighlightDto highlight1 = new HighlightDto(1L, videoId, 10, 5, "quiz",
                "Quiz Time", "Answer the question", "QUIZ", "{}");
        HighlightDto highlight2 = new HighlightDto(2L, videoId, 30, 8, "poll",
                "Vote Now", "Cast your vote", "POLL", "{}");

        when(highlightService.getHighlightsByVideoId(videoId))
                .thenReturn(Flux.just(highlight1, highlight2));

        // Act & Assert
        webTestClient.get()
                .uri("/api/highlights/video/{videoId}", videoId)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(HighlightDto.class)
                .hasSize(2)
                .contains(highlight1, highlight2);
    }

    @Test
    void getHighlightById_shouldReturnSingleHighlight() {
        // Arrange
        Long highlightId = 1L;
        HighlightDto highlight = new HighlightDto(highlightId, 1L, 10, 5, "quiz",
                "Quiz Time", "Answer the question", "QUIZ", "{}");

        when(highlightService.getHighlightById(highlightId)).thenReturn(Mono.just(highlight));

        // Act & Assert
        webTestClient.get()
                .uri("/api/highlights/{id}", highlightId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(HighlightDto.class)
                .isEqualTo(highlight);
    }
}
