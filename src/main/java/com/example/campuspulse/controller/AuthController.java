package com.example.campuspulse.controller;

import com.example.campuspulse.model.User;
import com.example.campuspulse.model.UserRole;
import com.example.campuspulse.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * This class exposes REST API endpoints.
 * Think of it as the "waiter" taking orders from customers.
 *
 * @RestController = @Controller + @ResponseBody
 * Means: All methods return JSON (not HTML pages)
 *
 * @RequestMapping("/api/auth")
 * Means: All endpoints start with /api/auth
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Endpoint: POST /api/auth/signup
     *
     * Request body (JSON):
     * {
     *   "email": "test@smvdu.ac.in",
     *   "password": "mypassword"
     * }
     *
     * Response: User object (JSON)
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            // Call service to create user
            User user = userService.createUser(
                    request.getEmail(),
                    request.getPassword(),
                    UserRole.STUDENT  // Default role
            );

            // Return success response (200 OK)
            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {
            // Return error response (400 Bad Request)
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Endpoint: POST /api/auth/login
     *
     * Request body:
     * {
     *   "email": "test@smvdu.ac.in",
     *   "password": "mypassword"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.login(
                    request.getEmail(),
                    request.getPassword()
            );

            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Endpoint: POST /api/auth/change-password
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(
                    request.getEmail(),
                    request.getOldPassword(),
                    request.getNewPassword()
            );

            return ResponseEntity.ok(new SuccessResponse("Password changed successfully"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    // ==========================================
    // INNER CLASSES (Request/Response DTOs)
    // ==========================================

    /**
     * DTO = Data Transfer Object
     * Simple classes to receive/send JSON
     */
    public static class SignupRequest {
        private String email;
        private String password;

        // Getters and setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class ChangePasswordRequest {
        private String email;
        private String oldPassword;
        private String newPassword;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getOldPassword() { return oldPassword; }
        public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }

    public static class ErrorResponse {
        private String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() { return error; }
    }

    public static class SuccessResponse {
        private String message;

        public SuccessResponse(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
    }
}