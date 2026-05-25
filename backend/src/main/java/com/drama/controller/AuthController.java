package com.drama.controller;

import com.drama.dto.AuthRequest;
import com.drama.dto.AuthResponse;
import com.drama.service.AuthService;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication operations
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user
     *
     * @param request the registration request
     * @return AuthResponse with user data
     */
    @PostMapping("/register")
    public AuthResponse register(@RequestBody AuthRequest request) {
        return authService.register(request);
    }

    /**
     * Login user
     *
     * @param request the login request
     * @return AuthResponse with user data
     */
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }

    /**
     * Get security question for password recovery
     *
     * @param username the username
     * @return AuthResponse with security question
     */
    @GetMapping("/question/{username}")
    public AuthResponse getSecurityQuestion(@PathVariable String username) {
        return authService.getSecurityQuestion(username);
    }

    /**
     * Recover password using security answer
     *
     * @param request the recovery request
     * @return AuthResponse with user data
     */
    @PostMapping("/recover")
    public AuthResponse recoverPassword(@RequestBody AuthRequest request) {
        return authService.recoverPassword(request);
    }
}