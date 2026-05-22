package com.drama.service;

import com.drama.dto.BranchDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchService {

    Flux<BranchDto> getBranchesByVideoId(Long videoId);

    Mono<BranchDto> getBranchById(Long id);
}