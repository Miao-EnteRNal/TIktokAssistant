package com.drama.dto;

public class DanmakuDto {

    private Long id;
    private Long videoId;
    private Long userId;
    private String content;
    private String color;
    private String fontSize;
    private Double timestamp;

    public DanmakuDto() {
    }

    public DanmakuDto(Long id, Long videoId, Long userId, String content,
                      String color, String fontSize, Double timestamp) {
        this.id = id;
        this.videoId = videoId;
        this.userId = userId;
        this.content = content;
        this.color = color;
        this.fontSize = fontSize;
        this.timestamp = timestamp;
    }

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getFontSize() {
        return fontSize;
    }

    public void setFontSize(String fontSize) {
        this.fontSize = fontSize;
    }

    public Double getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Double timestamp) {
        this.timestamp = timestamp;
    }
}
