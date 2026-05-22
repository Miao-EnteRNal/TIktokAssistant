package com.drama.service.impl;

import com.drama.dto.GeneratedContentDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AIContentServiceImpl
 *
 * @author Drama Platform Team
 */
class AIContentServiceImplTest {

    private MockWebServer mockWebServer;
    private AIContentServiceImpl aiContentService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws Exception {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        objectMapper = new ObjectMapper();

        String baseUrl = mockWebServer.url("/").toString();
        WebClient.Builder webClientBuilder = WebClient.builder()
                .baseUrl(baseUrl);

        aiContentService = new AIContentServiceImpl(webClientBuilder, objectMapper);
        // Set the apiKey field via reflection since @Value won't work in tests
        var apiKeyField = AIContentServiceImpl.class.getDeclaredField("apiKey");
        apiKeyField.setAccessible(true);
        apiKeyField.set(aiContentService, "test-api-key");
    }

    @AfterEach
    void tearDown() throws Exception {
        mockWebServer.shutdown();
    }

    @Test
    void generateBranchContent_shouldReturnContent_whenApiReturnsSuccess() throws Exception {
        // Arrange
        ObjectNode textNode = objectMapper.createObjectNode();
        textNode.put("type", "text");
        textNode.put("text", "The character decides to confront their rival in a dramatic showdown.");

        ArrayNode contentArray = objectMapper.createArrayNode();
        contentArray.add(textNode);

        ObjectNode responseBody = objectMapper.createObjectNode();
        responseBody.set("content", contentArray);
        responseBody.put("model", "claude-sonnet-4-6");

        mockWebServer.enqueue(new MockResponse()
                .setBody(objectMapper.writeValueAsString(responseBody))
                .addHeader("Content-Type", "application/json"));

        // Act
        var result = aiContentService.generateBranchContent("Generate a confrontation scene", "Drama about rival families");

        // Assert
        StepVerifier.create(result)
                .assertNext(dto -> {
                    assertNotNull(dto);
                    assertEquals("The character decides to confront their rival in a dramatic showdown.", dto.getContent());
                    assertEquals("text", dto.getType());
                })
                .verifyComplete();
    }

    @Test
    void generateBranchContent_shouldReturnFallbackContent_whenApiReturnsError() throws Exception {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("Internal Server Error"));

        // Act
        var result = aiContentService.generateBranchContent("Generate a scene", "Drama context");

        // Assert
        StepVerifier.create(result)
                .assertNext(dto -> {
                    assertNotNull(dto);
                    assertNotNull(dto.getContent());
                    assertEquals("text", dto.getType());
                    assertTrue(dto.getContent().contains("temporarily unavailable"));
                })
                .verifyComplete();
    }

    @Test
    void generateBranchContent_shouldReturnFallbackContent_whenApiResponseIsEmpty() throws Exception {
        // Arrange
        ObjectNode responseBody = objectMapper.createObjectNode();
        ArrayNode emptyArray = objectMapper.createArrayNode();
        responseBody.set("content", emptyArray);

        mockWebServer.enqueue(new MockResponse()
                .setBody(objectMapper.writeValueAsString(responseBody))
                .addHeader("Content-Type", "application/json"));

        // Act
        var result = aiContentService.generateBranchContent("Generate a scene", "Context");

        // Assert
        StepVerifier.create(result)
                .assertNext(dto -> {
                    assertNotNull(dto);
                    assertTrue(dto.getContent().contains("temporarily unavailable"));
                })
                .verifyComplete();
    }

    @Test
    void generateBranchContent_shouldReturnFallbackContent_whenNetworkError() {
        // Arrange - shut down server to simulate network error
        try {
            mockWebServer.shutdown();
        } catch (Exception e) {
            // ignore
        }

        // Act
        var result = aiContentService.generateBranchContent("Generate", "Context");

        // Assert
        StepVerifier.create(result)
                .assertNext(dto -> {
                    assertNotNull(dto);
                    assertTrue(dto.getContent().contains("temporarily unavailable"));
                    assertEquals("text", dto.getType());
                })
                .verifyComplete();
    }
}
