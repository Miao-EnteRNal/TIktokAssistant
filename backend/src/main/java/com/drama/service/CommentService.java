package com.drama.service;

import com.drama.dto.CommentDto;
import java.util.List;

public interface CommentService {

    List<CommentDto> getCommentsByVideoId(Long videoId, String sortBy);

    CommentDto createComment(Long videoId, Long userId, String content, Long parentId, Long replyToUserId);

    CommentDto likeComment(Long commentId);

    CommentDto pinComment(Long commentId);
}