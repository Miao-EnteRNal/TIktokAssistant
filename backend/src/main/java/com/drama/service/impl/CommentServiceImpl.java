package com.drama.service.impl;

import com.drama.dto.CommentDto;
import com.drama.entity.Comment;
import com.drama.entity.User;
import com.drama.repository.CommentRepository;
import com.drama.repository.UserRepository;
import com.drama.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public CommentServiceImpl(CommentRepository commentRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<CommentDto> getCommentsByVideoId(Long videoId, String sortBy) {
        List<Comment> comments;

        if ("time".equalsIgnoreCase(sortBy)) {
            comments = commentRepository.findByVideoIdOrderByCreatedAtDesc(videoId);
        } else {
            // Default: sort by pinned, likes, then time
            comments = commentRepository.findByVideoIdOrderByIsPinnedDescLikesDescCreatedAtDesc(videoId);
        }

        // Build user info map
        Map<Long, User> userMap = userRepository.findAllById(
            comments.stream()
                .map(Comment::getUserId)
                .distinct()
                .collect(Collectors.toList())
        ).stream().collect(Collectors.toMap(User::getId, u -> u));

        // Separate root comments and replies
        Map<Long, List<Comment>> repliesMap = comments.stream()
            .filter(c -> c.getParentId() != null)
            .collect(Collectors.groupingBy(Comment::getParentId));

        List<Comment> rootComments = comments.stream()
            .filter(c -> c.getParentId() == null)
            .collect(Collectors.toList());

        // Build comment tree
        return rootComments.stream()
            .map(comment -> toDto(comment, repliesMap, userMap))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentDto createComment(Long videoId, Long userId, String content, Long parentId, Long replyToUserId) {
        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setReplyToUserId(replyToUserId);
        comment.setLikes(0);
        comment.setIsPinned(false);

        Comment saved = commentRepository.save(comment);

        User user = userRepository.findById(userId).orElse(null);
        User replyToUser = replyToUserId != null ?
            userRepository.findById(replyToUserId).orElse(null) : null;

        return toDto(saved, null, user, replyToUser, new ArrayList<>());
    }

    @Override
    @Transactional
    public CommentDto likeComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + commentId));

        comment.setLikes(comment.getLikes() + 1);
        Comment saved = commentRepository.save(comment);

        User user = userRepository.findById(saved.getUserId()).orElse(null);
        return toDto(saved, null, user, null, new ArrayList<>());
    }

    @Override
    @Transactional
    public CommentDto pinComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + commentId));

        comment.setIsPinned(!comment.getIsPinned());
        Comment saved = commentRepository.save(comment);

        User user = userRepository.findById(saved.getUserId()).orElse(null);
        return toDto(saved, null, user, null, new ArrayList<>());
    }

    private CommentDto toDto(Comment comment, Map<Long, List<Comment>> repliesMap, Map<Long, User> userMap) {
        User user = userMap.get(comment.getUserId());
        User replyToUser = comment.getReplyToUserId() != null ?
            userMap.get(comment.getReplyToUserId()) : null;

        List<CommentDto> replies = new ArrayList<>();
        if (repliesMap != null && repliesMap.containsKey(comment.getId())) {
            replies = repliesMap.get(comment.getId()).stream()
                .map(reply -> toDto(reply, repliesMap, userMap))
                .collect(Collectors.toList());
        }

        return toDto(comment, repliesMap, user, replyToUser, replies);
    }

    private CommentDto toDto(Comment comment, Map<Long, List<Comment>> repliesMap,
                            User user, User replyToUser, List<CommentDto> replies) {
        return new CommentDto(
            comment.getId(),
            comment.getVideoId(),
            comment.getUserId(),
            user != null ? user.getUsername() : null,
            user != null ? user.getAvatar() : null,
            comment.getContent(),
            comment.getParentId(),
            comment.getReplyToUserId(),
            replyToUser != null ? replyToUser.getUsername() : null,
            comment.getLikes(),
            comment.getIsPinned(),
            comment.getCreatedAt(),
            replies
        );
    }
}
