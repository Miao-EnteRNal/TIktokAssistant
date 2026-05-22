package com.drama.integration;

import com.drama.dto.BranchDto;
import com.drama.dto.BranchOptionDto;
import com.drama.entity.Branch;
import com.drama.entity.BranchOption;
import com.drama.entity.Video;
import com.drama.repository.BranchOptionRepository;
import com.drama.repository.BranchRepository;
import com.drama.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class BranchFlowIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private BranchOptionRepository branchOptionRepository;

    private Video testVideo;
    private Branch testBranch1;
    private Branch testBranch2;

    @BeforeEach
    void setUp() {
        branchOptionRepository.deleteAll();
        branchRepository.deleteAll();
        videoRepository.deleteAll();

        testVideo = new Video();
        testVideo.setSeriesId(null);
        testVideo.setEpisode(1);
        testVideo.setTitle("Test Video");
        testVideo.setVideoUrl("https://example.com/test.mp4");
        testVideo.setDuration(5000);
        testVideo.setStatus("active");
        testVideo = videoRepository.save(testVideo);

        testBranch1 = new Branch();
        testBranch1.setVideoId(testVideo.getId());
        testBranch1.setTimestamp(1000);
        testBranch1.setTitle("Branch 1 - Choose your path");
        testBranch1.setType("choice");
        testBranch1.setIsActive(true);
        testBranch1 = branchRepository.save(testBranch1);

        BranchOption option1 = new BranchOption();
        option1.setBranchId(testBranch1.getId());
        option1.setOptionText("Path A - Happy ending");
        option1.setContentUrl("https://example.com/pathA.mp4");
        option1.setPromptTemplate("Generate a happy ending story");
        option1.setSortOrder(1);
        branchOptionRepository.save(option1);

        BranchOption option2 = new BranchOption();
        option2.setBranchId(testBranch1.getId());
        option2.setOptionText("Path B - Dramatic ending");
        option2.setContentUrl("https://example.com/pathB.mp4");
        option2.setPromptTemplate("Generate a dramatic ending story");
        option2.setSortOrder(2);
        branchOptionRepository.save(option2);

        testBranch2 = new Branch();
        testBranch2.setVideoId(testVideo.getId());
        testBranch2.setTimestamp(3000);
        testBranch2.setTitle("Branch 2 - Final decision");
        testBranch2.setType("input");
        testBranch2.setIsActive(true);
        testBranch2 = branchRepository.save(testBranch2);

        BranchOption option3 = new BranchOption();
        option3.setBranchId(testBranch2.getId());
        option3.setOptionText("Custom input");
        option3.setPromptTemplate("Generate custom story based on user input: {input}");
        option3.setSortOrder(1);
        branchOptionRepository.save(option3);
    }

    @Test
    void getBranchesByVideoId_shouldReturnBranchesWithOptions() {
        webTestClient.get()
                .uri("/api/branches/video/{videoId}", testVideo.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(BranchDto.class)
                .hasSize(2)
                .value(branches -> {
                    BranchDto branch1 = branches.stream()
                            .filter(b -> b.getTitle().equals("Branch 1 - Choose your path"))
                            .findFirst()
                            .orElse(null);
                    assert branch1 != null;
                    assert branch1.getVideoId().equals(testVideo.getId());
                    assert branch1.getTimestamp().equals(1000);
                    assert branch1.getIsActive().equals(true);
                    assert branch1.getOptions().size() == 2;

                    BranchOptionDto opt1 = branch1.getOptions().get(0);
                    assert opt1.getOptionText().equals("Path A - Happy ending");
                    assert opt1.getContentUrl().equals("https://example.com/pathA.mp4");
                    assert opt1.getPromptTemplate().equals("Generate a happy ending story");

                    BranchOptionDto opt2 = branch1.getOptions().get(1);
                    assert opt2.getOptionText().equals("Path B - Dramatic ending");
                });
    }

    @Test
    void getBranchesByVideoId_shouldReturnEmptyWhenNoBranches() {
        Video videoWithoutBranches = new Video();
        videoWithoutBranches.setSeriesId(null);
        videoWithoutBranches.setEpisode(2);
        videoWithoutBranches.setTitle("Video without branches");
        videoWithoutBranches.setVideoUrl("https://example.com/test2.mp4");
        videoWithoutBranches.setDuration(3000);
        videoWithoutBranches.setStatus("active");
        videoWithoutBranches = videoRepository.save(videoWithoutBranches);

        webTestClient.get()
                .uri("/api/branches/video/{videoId}", videoWithoutBranches.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(BranchDto.class)
                .hasSize(0);
    }

    @Test
    void getBranchById_shouldReturnBranchDetails() {
        webTestClient.get()
                .uri("/api/branches/{id}", testBranch1.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(BranchDto.class)
                .value(branch -> {
                    assert branch.getId().equals(testBranch1.getId());
                    assert branch.getVideoId().equals(testVideo.getId());
                    assert branch.getTitle().equals("Branch 1 - Choose your path");
                    assert branch.getTimestamp().equals(1000);
                    assert branch.getType().equals("choice");
                    assert branch.getIsActive().equals(true);
                    assert branch.getOptions().size() == 2;
                });
    }

    @Test
    void getBranchById_shouldReturnEmptyWhenNotFound() {
        webTestClient.get()
                .uri("/api/branches/{id}", 999L)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .isEmpty();
    }
}