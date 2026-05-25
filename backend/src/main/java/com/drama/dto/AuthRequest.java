package com.drama.dto;

/**
 * DTO for authentication requests
 *
 * @author Drama Platform Team
 */
public record AuthRequest(
    String username,
    String password,
    String securityAnswer
) {}