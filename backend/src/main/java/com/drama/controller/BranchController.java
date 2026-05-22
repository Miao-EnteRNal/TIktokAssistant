package com.drama.controller;

import com.drama.dto.BranchDto;
import com.drama.service.BranchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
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
}
