package com.drama.dto;

public class InteractionStatsDto {

    private Long highlightId;
    private String interactionType;
    private Long count;

    public InteractionStatsDto() {
    }

    public InteractionStatsDto(Long highlightId, String interactionType, Long count) {
        this.highlightId = highlightId;
        this.interactionType = interactionType;
        this.count = count;
    }

    public Long getHighlightId() {
        return highlightId;
    }

    public void setHighlightId(Long highlightId) {
        this.highlightId = highlightId;
    }

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}