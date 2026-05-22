package com.drama.controller;

import com.drama.dto.BranchDto;
import com.drama.dto.GenerateContentRequest;
import com.drama.dto.GeneratedContentDto;
import com.drama.service.AIContentService;
import com.drama.service.BranchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST Controller for Branch resources
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api/branches")
public class BranchController {

    private final BranchService branchService;
    private final AIContentService aiContentService;

    public BranchController(BranchService branchService, AIContentService aiContentService) {
        this.branchService = branchService;
        this.aiContentService = aiContentService;
    }

    /**
     * Get all branches for a specific video
     *
     * @param videoId the video ID
     * @return Flux of BranchDto objects
     */
    @GetMapping("/video/{videoId}")
    public Flux<BranchDto> getBranchesByVideo(@PathVariable Long videoId) {
        return branchService.getBranchesByVideoId(videoId);
    }

    /**
     * Get a branch by ID
     *
     * @param id the branch ID
     * @return Mono of BranchDto
     */
    @GetMapping("/{id}")
    public Mono<BranchDto> getBranch(@PathVariable Long id) {
        return branchService.getBranchById(id);
    }

    /**
     * Generate AI content for a branch
     *
     * @param request the content generation request
     * @return Mono of GeneratedContentDto
     */
    @PostMapping("/generate")
    public Mono<GeneratedContentDto> generateContent(@RequestBody GenerateContentRequest request) {
        return aiContentService.generateBranchContent(request.getPrompt(), request.getContext());
    }
}
