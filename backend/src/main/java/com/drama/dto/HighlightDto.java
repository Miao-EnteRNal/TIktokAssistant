package com.drama.dto;

public class HighlightDto {

    private Long id;
    private Long videoId;
    private Integer timestamp;
    private Integer duration;
    private String type;
    private String title;
    private String description;
    private String interactionType;
    private String config;

    public HighlightDto() {
    }

    public HighlightDto(Long id, Long videoId, Integer timestamp, Integer duration,
                        String type, String title, String description, String interactionType, String config) {
        this.id = id;
        this.videoId = videoId;
        this.timestamp = timestamp;
        this.duration = duration;
        this.type = type;
        this.title = title;
        this.description = description;
        this.interactionType = interactionType;
        this.config = config;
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

    public Integer getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Integer timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }
}