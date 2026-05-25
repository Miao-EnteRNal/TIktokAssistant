package com.drama.controller;

import com.drama.dto.CommentDto;
import com.drama.service.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/{videoId}")
    public ResponseEntity<List<CommentDto>> getComments(
            @PathVariable Long videoId,
            @RequestParam(defaultValue = "hot") String sortBy) {
        List<CommentDto> comments = commentService.getCommentsByVideoId(videoId, sortBy);
        return ResponseEntity.ok(comments);
    }

    @PostMapping
    public ResponseEntity<CommentDto> createComment(@RequestBody Map<String, Object> request) {
        Long videoId = Long.valueOf(request.get("videoId").toString());
        Long userId = Long.valueOf(request.get("userId").toString());
        String content = request.get("content").toString();
        Long parentId = request.containsKey("parentId") ?
            Long.valueOf(request.get("parentId").toString()) : null;
        Long replyToUserId = request.containsKey("replyToUserId") ?
            Long.valueOf(request.get("replyToUserId").toString()) : null;

        CommentDto comment = commentService.createComment(videoId, userId, content, parentId, replyToUserId);
        return ResponseEntity.ok(comment);
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<CommentDto> likeComment(@PathVariable Long id) {
        CommentDto comment = commentService.likeComment(id);
        return ResponseEntity.ok(comment);
    }

    @PostMapping("/{id}/pin")
    public ResponseEntity<CommentDto> pinComment(@PathVariable Long id) {
        CommentDto comment = commentService.pinComment(id);
        return ResponseEntity.ok(comment);
    }
}
