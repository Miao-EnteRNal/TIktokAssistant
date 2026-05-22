package com.drama.controller;

import com.drama.dto.BranchDto;
import com.drama.service.BranchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;

import static org.mockito.Mockito.when;

@WebFluxTest(BranchController.class)
class BranchControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private BranchService branchService;

    @Test
    void getBranchesByVideoId_shouldReturnListOfBranches() {
        // Arrange
        Long videoId = 1L;
        BranchDto branch1 = new BranchDto(1L, videoId, 10, "Choose Path", "CHOICE",
                Collections.emptyList());
        BranchDto branch2 = new BranchDto(2L, videoId, 30, "Select Outcome", "CHOICE",
                Collections.emptyList());

        when(branchService.getBranchesByVideoId(videoId)).thenReturn(Flux.just(branch1, branch2));

        // Act & Assert
        webTestClient.get()
                .uri("/api/branches/video/{videoId}", videoId)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(BranchDto.class)
                .hasSize(2)
                .contains(branch1, branch2);
    }

    @Test
    void getBranchById_shouldReturnSingleBranch() {
        // Arrange
        Long branchId = 1L;
        BranchDto branch = new BranchDto(branchId, 1L, 10, "Choose Path", "CHOICE",
                Collections.emptyList());

        when(branchService.getBranchById(branchId)).thenReturn(Mono.just(branch));

        // Act & Assert
        webTestClient.get()
                .uri("/api/branches/{id}", branchId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BranchDto.class)
                .isEqualTo(branch);
    }
}
