package com.drama.service;

import com.drama.dto.AuthRequest;
import com.drama.dto.AuthResponse;
import com.drama.entity.User;
import com.drama.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for authentication operations
 *
 * @author Drama Platform Team
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Register a new user
     *
     * @param request the registration request
     * @return AuthResponse with user data on success, or error message on failure
     */
    @Transactional
    public AuthResponse register(AuthRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.username())) {
            return AuthResponse.failure("用户名已存在");
        }

        // Create new user with encoded passwords
        User user = new User();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setSecurityAnswerHash(passwordEncoder.encode(request.securityAnswer().toLowerCase()));
        user.setSecurityQuestion("您的出生城市是？"); // Default question

        user = userRepository.save(user);

        return AuthResponse.success(user.getId(), user.getUsername(), user.getAvatar());
    }

    /**
     * Authenticate user login
     *
     * @param request the login request
     * @return AuthResponse with user data on success, or error message on failure
     */
    public AuthResponse login(AuthRequest request) {
        // Find user by username
        User user = userRepository.findByUsername(request.username());

        if (user == null) {
            return AuthResponse.failure("用户名或密码错误");
        }

        // Verify password
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            return AuthResponse.failure("用户名或密码错误");
        }

        return AuthResponse.success(user.getId(), user.getUsername(), user.getAvatar());
    }

    /**
     * Get security question for a user (for password recovery)
     *
     * @param username the username
     * @return AuthResponse with security question, or error message if user not found
     */
    public AuthResponse getSecurityQuestion(String username) {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return AuthResponse.failure("用户不存在");
        }

        return AuthResponse.withQuestion(user.getUsername(), user.getSecurityQuestion());
    }

    /**
     * Recover password using security answer
     *
     * @param request the recovery request with username, security answer, and new password
     * @return AuthResponse with user data on success, or error message on failure
     */
    @Transactional
    public AuthResponse recoverPassword(AuthRequest request) {
        User user = userRepository.findByUsername(request.username());

        if (user == null) {
            return AuthResponse.failure("用户不存在");
        }

        // Verify security answer (case-insensitive)
        if (!passwordEncoder.matches(request.securityAnswer().toLowerCase(), user.getSecurityAnswerHash())) {
            return AuthResponse.failure("安全问题答案错误");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        userRepository.save(user);

        return AuthResponse.success(user.getId(), user.getUsername(), user.getAvatar());
    }
}