package com.drama.dto;

public class BranchOptionDto {

    private Long id;
    private String optionText;
    private String contentUrl;
    private Integer sortOrder;

    public BranchOptionDto() {
    }

    public BranchOptionDto(Long id, String optionText, String contentUrl, Integer sortOrder) {
        this.id = id;
        this.optionText = optionText;
        this.contentUrl = contentUrl;
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOptionText() {
        return optionText;
    }

    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }

    public String getContentUrl() {
        return contentUrl;
    }

    public void setContentUrl(String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}