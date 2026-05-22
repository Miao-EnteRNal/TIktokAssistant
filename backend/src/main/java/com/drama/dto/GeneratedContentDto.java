package com.drama.dto;

/**
 * DTO for generated content from AI
 *
 * @author Drama Platform Team
 */
public class GeneratedContentDto {
    private String content;
    private String type; // "text" or "video"

    public GeneratedContentDto() {
    }

    public GeneratedContentDto(String content, String type) {
        this.content = content;
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
