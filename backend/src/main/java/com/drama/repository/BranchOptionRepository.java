package com.drama.repository;

import com.drama.entity.BranchOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BranchOptionRepository extends JpaRepository<BranchOption, Long> {

    List<BranchOption> findByBranchIdOrderBySortOrder(Long branchId);
}
