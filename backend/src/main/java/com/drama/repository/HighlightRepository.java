package com.drama.repository;

import com.drama.entity.Highlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HighlightRepository extends JpaRepository<Highlight, Long> {

    List<Highlight> findByVideoIdOrderByTimestamp(Long videoId);
}
