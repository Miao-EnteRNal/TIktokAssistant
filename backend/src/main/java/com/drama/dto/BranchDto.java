package com.drama.dto;

import java.util.List;

public class BranchDto {

    private Long id;
    private Long videoId;
    private Integer timestamp;
    private String title;
    private String type;
    private List<BranchOptionDto> options;

    public BranchDto() {
    }

    public BranchDto(Long id, Long videoId, Integer timestamp, String title,
                     String type, List<BranchOptionDto> options) {
        this.id = id;
        this.videoId = videoId;
        this.timestamp = timestamp;
        this.title = title;
        this.type = type;
        this.options = options;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<BranchOptionDto> getOptions() {
        return options;
    }

    public void setOptions(List<BranchOptionDto> options) {
        this.options = options;
    }
}