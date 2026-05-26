package com.drama.controller;

import com.drama.dto.AuthResponse;
import com.drama.entity.User;
import com.drama.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for user profile management
 *
 * @author Drama Platform Team
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final String uploadDir;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        // Use absolute path for upload directory
        this.uploadDir = Paths.get("uploads/avatars").toAbsolutePath().toString();
    }

    /**
     * Upload avatar image for current user
     *
     * @param userId the user ID (from authentication context in production)
     * @param file the avatar image file
     * @return ResponseEntity with upload result
     */
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam Long userId,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件不能为空");
            return ResponseEntity.badRequest().body(response);
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "只能上传图片文件");
            return ResponseEntity.badRequest().body(response);
        }

        // Find user
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        try {
            // Create upload directory if not exists
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("Created upload directory: " + uploadPath.toAbsolutePath());
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;

            // Save file using absolute path
            Path filePath = uploadPath.resolve(filename);
            System.out.println("Saving avatar to: " + filePath.toAbsolutePath());
            file.transferTo(filePath.toAbsolutePath().toFile());

            // Update user avatar URL
            String avatarUrl = "/uploads/avatars/" + filename;
            user.setAvatar(avatarUrl);
            userRepository.save(user);

            System.out.println("Avatar uploaded successfully for user " + userId + ": " + avatarUrl);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "头像上传成功");
            response.put("avatarUrl", avatarUrl);
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            System.err.println("Error uploading avatar for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } catch (Exception e) {
            System.err.println("Unexpected error uploading avatar for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Update username for current user
     *
     * @param userId the user ID (from authentication context in production)
     * @param request the request body containing new username
     * @return AuthResponse with result
     */
    @PutMapping("/username")
    public ResponseEntity<AuthResponse> updateUsername(
            @RequestParam Long userId,
            @RequestBody Map<String, String> request) {

        String newUsername = request.get("username");
        if (newUsername == null || newUsername.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.failure("用户名不能为空"));
        }

        if (newUsername.length() > 16) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.failure("用户名长度不能超过16个字符"));
        }

        // Find user
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(AuthResponse.failure("用户不存在"));
        }

        // Check if username is already taken by another user
        User existingUser = userRepository.findByUsername(newUsername);
        if (existingUser != null && !existingUser.getId().equals(userId)) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.failure("用户名已被使用"));
        }

        // Update username
        user.setUsername(newUsername);
        userRepository.save(user);

        return ResponseEntity.ok(AuthResponse.success(user.getId(), user.getUsername()));
    }

    /**
     * Update password for current user (requires current password verification)
     *
     * @param userId the user ID (from authentication context in production)
     * @param request the request body containing current and new password
     * @return AuthResponse with result
     */
    @PutMapping("/password")
    public ResponseEntity<AuthResponse> updatePassword(
            @RequestParam Long userId,
            @RequestBody Map<String, String> request) {

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.failure("当前密码不能为空"));
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.failure("新密码不能为空"));
        }

        // Find user
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(AuthResponse.failure("用户不存在"));
        }

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.failure("当前密码错误"));
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(AuthResponse.success(user.getId(), user.getUsername()));
    }

    /**
     * Get current user profile
     *
     * @param userId the user ID (from authentication context in production)
     * @return ResponseEntity with user profile data
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getProfile(@RequestParam Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("avatar", user.getAvatar());
        response.put("createdAt", user.getCreatedAt());
        response.put("updatedAt", user.getUpdatedAt());

        return ResponseEntity.ok(response);
    }
}
