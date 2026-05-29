package com.drama.controller;

import com.drama.dto.CommentDto;
import com.drama.entity.Comment;
import com.drama.repository.CommentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final DataSource dataSource;

    public CommentController(CommentRepository commentRepository, DataSource dataSource) {
        this.commentRepository = commentRepository;
        this.dataSource = dataSource;
    }

    /**
     * 获取某个视频的所有评论（包含回复）
     */
    @GetMapping("/video/{videoId}")
    public ResponseEntity<List<CommentDto>> getVideoComments(@PathVariable Long videoId) {
        // 只获取主评论（parentId为null）
        List<Comment> comments = commentRepository.findByVideoIdAndParentIdIsNullOrderByCreatedAtDesc(videoId);
        List<CommentDto> commentDtos = comments.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(commentDtos);
    }

    /**
     * 获取某条评论的所有回复
     */
    @GetMapping("/{commentId}/replies")
    public ResponseEntity<List<CommentDto>> getCommentReplies(@PathVariable Long commentId) {
        List<Comment> replies = commentRepository.findByParentIdOrderByCreatedAtAsc(commentId);
        List<CommentDto> replyDtos = replies.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(replyDtos);
    }

    /**
     * 添加评论或回复
     */
    @PostMapping(value = "/video/{videoId}", produces = "application/json; charset=UTF-8")
    public ResponseEntity<Map<String, Object>> addComment(
            @PathVariable Long videoId,
            @RequestBody Map<String, Object> request) {

        try {
            Long userId = request.get("userId") != null ?
                ((Number) request.get("userId")).longValue() : null;
            String userName = (String) request.get("userName");
            String avatarUrl = (String) request.get("avatarUrl");
            String content = (String) request.get("content");
            Long parentId = request.get("parentId") != null ?
                ((Number) request.get("parentId")).longValue() : null;
            String replyToUserName = (String) request.get("replyToUserName");

            if (userName == null || userName.trim().isEmpty()) {
                userName = "匿名用户";
            }

            if (content == null || content.trim().isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "评论内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            Comment comment = new Comment();
            comment.setVideoId(videoId);
            comment.setUserId(userId);
            comment.setUserName(userName.trim());
            comment.setAvatarUrl(avatarUrl);
            comment.setContent(content.trim());
            comment.setParentId(parentId);
            comment.setReplyToUserName(replyToUserName);
            comment.setCreatedAt(LocalDateTime.now());
            comment.setUpdatedAt(LocalDateTime.now());

            Comment savedComment = commentRepository.save(comment);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", parentId != null ? "回复成功" : "评论成功");
            response.put("comment", convertToDto(savedComment));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取视频评论数量
     */
    @GetMapping("/video/{videoId}/count")
    public ResponseEntity<Map<String, Object>> getCommentCount(@PathVariable Long videoId) {
        int count = commentRepository.countByVideoId(videoId);

        Map<String, Object> response = new HashMap<>();
        response.put("count", count);

        return ResponseEntity.ok(response);
    }

    /**
     * 重建评论表（开发环境）
     */
    @PostMapping("/admin/rebuild-table")
    public ResponseEntity<Map<String, Object>> rebuildCommentsTable() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            // 删除旧表
            stmt.execute("DROP TABLE IF EXISTS comments");

            // 创建新表
            stmt.execute("""
                CREATE TABLE comments (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    video_id BIGINT NOT NULL,
                    user_id BIGINT,
                    user_name VARCHAR(255) NOT NULL,
                    avatar_url VARCHAR(500),
                    content TEXT NOT NULL,
                    parent_id BIGINT,
                    reply_to_user_name VARCHAR(255),
                    created_at DATETIME NOT NULL,
                    updated_at DATETIME
                ) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
            """);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "评论表重建成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "重建失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(response);
        }
    }

    private CommentDto convertToDto(Comment comment) {
        return new CommentDto(
                comment.getId(),
                comment.getVideoId(),
                comment.getUserId(),
                comment.getUserName(),
                comment.getAvatarUrl(),
                comment.getContent(),
                comment.getParentId(),
                comment.getReplyToUserName(),
                comment.getCreatedAt()
        );
    }
}
