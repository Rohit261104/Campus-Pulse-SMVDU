package com.example.campuspulse.dto;

import com.example.campuspulse.model.UserRole;

/**
 * Data Transfer Objects for Admin endpoints.
 * All DTOs in one file for simplicity.
 */
public class AdminDTOs {

    // ==========================================
    // REQUEST DTOs
    // ==========================================

    /**
     * Create single user request
     */
    public static class CreateUserRequest {
        private String email;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    /**
     * Create admin user request
     */
    public static class CreateAdminRequest {
        private String email;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    /**
     * Change role request
     */
    public static class ChangeRoleRequest {
        private UserRole newRole;

        public UserRole getNewRole() { return newRole; }
        public void setNewRole(UserRole newRole) { this.newRole = newRole; }
    }

    // ==========================================
    // RESPONSE DTOs
    // ==========================================

    /**
     * Generic success response
     */
    public static class SuccessResponse {
        private String message;

        public SuccessResponse(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
    }

    /**
     * Generic error response
     */
    public static class ErrorResponse {
        private String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() { return error; }
    }

    /**
     * CSV import response
     */
    public static class CsvImportResponse {
        private boolean success;
        private int usersCreated;
        private String message;

        public CsvImportResponse(boolean success, int usersCreated, String message) {
            this.success = success;
            this.usersCreated = usersCreated;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public int getUsersCreated() { return usersCreated; }
        public String getMessage() { return message; }
    }
}