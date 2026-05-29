package com.drama.repository;

import com.drama.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByVideoIdAndUserId(Long videoId, Long userId);

    boolean existsByVideoIdAndUserId(Long videoId, Long userId);

    @Query("SELECT COUNT(l) FROM Like l WHERE l.videoId = :videoId")
    long countByVideoId(Long videoId);

    void deleteByVideoIdAndUserId(Long videoId, Long userId);
}