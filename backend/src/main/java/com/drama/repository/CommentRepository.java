package com.drama.repository;

import com.drama.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    // 获取视频的所有主评论（按时间倒序）
    List<Comment> findByVideoIdAndParentIdIsNullOrderByCreatedAtDesc(Long videoId);

    // 获取某条评论的所有回复（按时间正序）
    List<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);

    // 获取视频的所有评论（包含回复）
    List<Comment> findByVideoIdOrderByCreatedAtDesc(Long videoId);

    // 统计视频评论数
    int countByVideoId(Long videoId);
}