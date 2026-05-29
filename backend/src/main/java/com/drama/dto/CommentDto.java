package com.drama.dto;

import java.time.LocalDateTime;

public class CommentDto {

    private Long id;
    private Long videoId;
    private Long userId;
    private String userName;
    private String avatarUrl;
    private String content;
    private Long parentId;
    private String replyToUserName;
    private LocalDateTime createdAt;

    public CommentDto() {
    }

    public CommentDto(Long id, Long videoId, Long userId, String userName, String avatarUrl,
                     String content, Long parentId, String replyToUserName, LocalDateTime createdAt) {
        this.id = id;
        this.videoId = videoId;
        this.userId = userId;
        this.userName = userName;
        this.avatarUrl = avatarUrl;
        this.content = content;
        this.parentId = parentId;
        this.replyToUserName = replyToUserName;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getReplyToUserName() {
        return replyToUserName;
    }

    public void setReplyToUserName(String replyToUserName) {
        this.replyToUserName = replyToUserName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}