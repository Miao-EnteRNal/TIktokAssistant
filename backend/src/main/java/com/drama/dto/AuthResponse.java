package com.drama.dto;

/**
 * DTO for authentication responses
 *
 * @author Drama Platform Team
 */
public record AuthResponse(
    boolean success,
    String message,
    Long userId,
    String username,
    String securityQuestion
) {
    /**
     * Create a success response with user data
     */
    public static AuthResponse success(Long userId, String username) {
        return new AuthResponse(true, "Success", userId, username, null);
    }

    /**
     * Create a failure response with message
     */
    public static AuthResponse failure(String message) {
        return new AuthResponse(false, message, null, null, null);
    }

    /**
     * Create a response with security question for password recovery
     */
    public static AuthResponse withQuestion(String username, String question) {
        return new AuthResponse(true, null, null, username, question);
    }
}