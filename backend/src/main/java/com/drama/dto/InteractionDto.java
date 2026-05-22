package com.drama.dto;

import java.time.LocalDateTime;

public class InteractionDto {

    private Long id;
    private Long highlightId;
    private Long userId;
    private String interactionType;
    private String content;
    private LocalDateTime createdAt;

    public InteractionDto() {
    }

    public InteractionDto(Long id, Long highlightId, Long userId,
                          String interactionType, String content, LocalDateTime createdAt) {
        this.id = id;
        this.highlightId = highlightId;
        this.userId = userId;
        this.interactionType = interactionType;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHighlightId() {
        return highlightId;
    }

    public void setHighlightId(Long highlightId) {
        this.highlightId = highlightId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}