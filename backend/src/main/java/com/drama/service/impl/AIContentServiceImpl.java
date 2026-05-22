package com.drama.service.impl;

import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.ContentBlock;
import com.drama.dto.GeneratedContentDto;
import com.drama.service.AIContentService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Implementation of AIContentService using Claude API
 *
 * @author Drama Platform Team
 */
@Service
public class AIContentServiceImpl implements AIContentService {

    private static final Logger logger = LoggerFactory.getLogger(AIContentServiceImpl.class);
    private static final String CLAUDE_API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL = "claude-sonnet-4-6";
    private static final int MAX_TOKENS = 1024;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${claude.api.key}")
    private String apiKey;

    public AIContentServiceImpl(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    @Override
    @Async
    public Mono<GeneratedContentDto> generateBranchContent(String prompt, String context) {
        logger.debug("Generating content for prompt: {} with context: {}", prompt, context);

        return webClient.post()
                .uri(CLAUDE_API_URL)
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("Content-Type", "application/json")
                .bodyValue(buildRequestBody(prompt, context))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(this::extractContent)
                .onErrorResume(error -> {
                    logger.error("Error calling Claude API: {}", error.getMessage(), error);
                    return Mono.just(getFallbackContent());
                });
    }

    private Map<String, Object> buildRequestBody(String prompt, String context) {
        String systemPrompt = "You are a creative drama scriptwriter. Generate engaging branch content for an interactive drama based on the user's prompt and context.";
        String userMessage = String.format("Context: %s\n\nUser Prompt: %s\n\nGenerate creative content for this drama branch:", context, prompt);

        return Map.of(
                "model", MODEL,
                "max_tokens", MAX_TOKENS,
                "system", systemPrompt,
                "messages", List.of(
                        Map.of("role", "user", "content", userMessage)
                )
        );
    }

    private GeneratedContentDto extractContent(JsonNode response) {
        try {
            JsonNode contentArray = response.path("content");
            if (contentArray.isArray() && contentArray.size() > 0) {
                JsonNode firstContent = contentArray.get(0);
                String text = firstContent.path("text").asText();
                return new GeneratedContentDto(text, "text");
            }
        } catch (Exception e) {
            logger.error("Error parsing Claude API response: {}", e.getMessage(), e);
        }
        return getFallbackContent();
    }

    private GeneratedContentDto getFallbackContent() {
        return new GeneratedContentDto(
                "We're sorry, the AI content generation is temporarily unavailable. Please try again later or choose a predefined option.",
                "text"
        );
    }
}
