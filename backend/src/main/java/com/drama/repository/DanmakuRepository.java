package com.drama.repository;

import com.drama.entity.Danmaku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DanmakuRepository extends JpaRepository<Danmaku, Long> {

    List<Danmaku> findByVideoIdOrderByTimestampAsc(Long videoId);
}
