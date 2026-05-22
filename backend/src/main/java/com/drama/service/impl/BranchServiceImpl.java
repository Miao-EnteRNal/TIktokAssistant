package com.drama.service.impl;

import com.drama.dto.BranchDto;
import com.drama.dto.BranchOptionDto;
import com.drama.entity.Branch;
import com.drama.entity.BranchOption;
import com.drama.repository.BranchOptionRepository;
import com.drama.repository.BranchRepository;
import com.drama.service.BranchService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final BranchOptionRepository branchOptionRepository;

    public BranchServiceImpl(BranchRepository branchRepository, BranchOptionRepository branchOptionRepository) {
        this.branchRepository = branchRepository;
        this.branchOptionRepository = branchOptionRepository;
    }

    @Override
    public Flux<BranchDto> getBranchesByVideoId(Long videoId) {
        return Mono.fromCallable(() -> branchRepository.findByVideoIdAndIsActiveTrueOrderByTimestamp(videoId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(branches -> Flux.fromIterable(branches).map(this::toDto));
    }

    @Override
    public Mono<BranchDto> getBranchById(Long id) {
        return Mono.fromCallable(() -> branchRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optional -> optional.map(Mono::just).orElse(Mono.empty()))
                .map(this::toDto);
    }

    private BranchDto toDto(Branch branch) {
        List<BranchOption> options = branchOptionRepository.findByBranchIdOrderBySortOrder(branch.getId());
        List<BranchOptionDto> optionDtos = options.stream()
                .map(this::toOptionDto)
                .collect(Collectors.toList());

        return new BranchDto(
                branch.getId(),
                branch.getVideoId(),
                branch.getTimestamp(),
                branch.getTitle(),
                branch.getType(),
                optionDtos
        );
    }

    private BranchOptionDto toOptionDto(BranchOption option) {
        return new BranchOptionDto(
                option.getId(),
                option.getOptionText(),
                option.getContentUrl(),
                option.getSortOrder()
        );
    }
}