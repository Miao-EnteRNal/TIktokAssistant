package com.drama.service;

import com.drama.dto.GeneratedContentDto;
import reactor.core.publisher.Mono;

/**
 * Service interface for AI content generation
 *
 * @author Drama Platform Team
 */
public interface AIContentService {

    /**
     * Generate branch content using AI
     *
     * @param prompt the user's custom prompt
     * @param context the context for generation (video title, description, etc.)
     * @return Mono of GeneratedContentDto
     */
    Mono<GeneratedContentDto> generateBranchContent(String prompt, String context);
}
