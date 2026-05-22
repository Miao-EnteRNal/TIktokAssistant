package com.drama.dto;

/**
 * DTO for content generation request
 *
 * @author Drama Platform Team
 */
public class GenerateContentRequest {
    private String prompt;
    private String context;
    private Long branchId;

    public GenerateContentRequest() {
    }

    public GenerateContentRequest(String prompt, String context, Long branchId) {
        this.prompt = prompt;
        this.context = context;
        this.branchId = branchId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
