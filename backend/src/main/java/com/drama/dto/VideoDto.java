package com.drama.dto;

import java.time.LocalDateTime;

public class VideoDto {

    private Long id;
    private Long seriesId;
    private Integer episode;
    private String title;
    private String videoUrl;
    private Integer duration;
    private String status;
    private LocalDateTime createdAt;

    public VideoDto() {
    }

    public VideoDto(Long id, Long seriesId, Integer episode, String title,
                    String videoUrl, Integer duration, String status, LocalDateTime createdAt) {
        this.id = id;
        this.seriesId = seriesId;
        this.episode = episode;
        this.title = title;
        this.videoUrl = videoUrl;
        this.duration = duration;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSeriesId() {
        return seriesId;
    }

    public void setSeriesId(Long seriesId) {
        this.seriesId = seriesId;
    }

    public Integer getEpisode() {
        return episode;
    }

    public void setEpisode(Integer episode) {
        this.episode = episode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}