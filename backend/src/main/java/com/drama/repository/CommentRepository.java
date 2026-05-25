package com.drama.repository;

import com.drama.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByVideoIdOrderByIsPinnedDescLikesDescCreatedAtDesc(Long videoId);

    List<Comment> findByVideoIdOrderByCreatedAtDesc(Long videoId);

    List<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);
}
