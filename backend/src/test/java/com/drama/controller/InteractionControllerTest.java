package com.drama.controller;

import com.drama.dto.InteractionDto;
import com.drama.service.InteractionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;

@WebFluxTest(InteractionController.class)
class InteractionControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private InteractionService interactionService;

    @Test
    void createInteraction_shouldReturnCreatedInteraction() {
        // Arrange
        Long highlightId = 1L;
        Long userId = 100L;
        String type = "QUIZ";
        String content = "Option A";

        InteractionDto createdInteraction = new InteractionDto(
                1L, highlightId, userId, type, content, LocalDateTime.now());

        when(interactionService.createInteraction(highlightId, userId, type, content))
                .thenReturn(Mono.just(createdInteraction));

        // Act & Assert
        webTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/api/interactions")
                        .queryParam("highlightId", highlightId)
                        .queryParam("userId", userId)
                        .queryParam("type", type)
                        .queryParam("content", content)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(InteractionDto.class)
                .isEqualTo(createdInteraction);
    }

    @Test
    void getInteractionCount_shouldReturnCount() {
        // Arrange
        Long highlightId = 1L;
        when(interactionService.getInteractionCount(highlightId)).thenReturn(Mono.just(42L));

        // Act & Assert
        webTestClient.get()
                .uri("/api/interactions/count/{highlightId}", highlightId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Long.class)
                .isEqualTo(42L);
    }
}
