package com.drama.repository;

import com.drama.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findBySeriesId(Long seriesId);

    List<Video> findByTitleContainingIgnoreCase(String keyword);

    Video findByVideoUrl(String videoUrl);
}
