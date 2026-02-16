package com.example.campuspulse.controller;

import com.example.campuspulse.dto.AdminDTOs.*;
import com.example.campuspulse.model.User;
import com.example.campuspulse.service.AdminService;
import com.example.campuspulse.service.CsvImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Admin controller for user management operations.
 *
 * All endpoints require SYSTEM_ADMIN role (to be enforced with JWT later).
 * For now, manually pass admin ID in requests.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final CsvImportService csvImportService;

    @Autowired
    public AdminController(AdminService adminService,
                           CsvImportService csvImportService) {
        this.adminService = adminService;
        this.csvImportService = csvImportService;
    }

    /**
     * Create single user account.
     * Auto-detects role: STUDENT or EVENT_COORDINATOR.
     *
     * POST /api/admin/users
     * Body: { "email": "23bcs060@smvdu.ac.in" }
     *
     * Returns: User object with auto-filled data
     */
    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        try {
            // TODO: Get admin ID from JWT token
            Long adminId = 1L; // Temporary hardcoded

            User user = adminService.createUser(request.getEmail(), adminId);
            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Create admin user account.
     * Role is always SYSTEM_ADMIN.
     *
     * POST /api/admin/users/admin
     * Body: { "email": "dean@smvdu.ac.in" }
     */
    @PostMapping("/users/admin")
    public ResponseEntity<?> createAdmin(@RequestBody CreateAdminRequest request) {
        try {
            // TODO: Get admin ID from JWT token
            Long adminId = 1L;

            User admin = adminService.createAdmin(request.getEmail(), adminId);
            return ResponseEntity.ok(admin);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Bulk import users from CSV file.
     * CSV format: Just emails, one per line.
     *
     * POST /api/admin/users/bulk
     * Content-Type: multipart/form-data
     * file: users.csv
     */
    @PostMapping("/users/bulk")
    public ResponseEntity<?> bulkImport(@RequestParam("file") MultipartFile file) {
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("File is empty"));
            }

            if (!file.getOriginalFilename().endsWith(".csv")) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("File must be CSV format"));
            }

            // TODO: Get admin ID from JWT token
            Long adminId = 1L;

            // Import
            CsvImportService.CsvImportResult result =
                    csvImportService.importUsers(file, adminId);

            if (result.isSuccess()) {
                return ResponseEntity.ok(
                        new CsvImportResponse(
                                true,
                                result.getUsersCreated(),
                                "Successfully imported " + result.getUsersCreated() + " users"
                        )
                );
            } else {
                return ResponseEntity.badRequest()
                        .body(new CsvImportResponse(
                                false,
                                0,
                                "Import failed: " + String.join(", ", result.getMessages())
                        ));
            }

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Get all users (paginated).
     *
     * GET /api/admin/users?page=0&size=20
     */
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = adminService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Get user by ID.
     *
     * GET /api/admin/users/{id}
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = adminService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Change user role (promote/demote).
     *
     * PUT /api/admin/users/{id}/role
     * Body: { "newRole": "FACULTY_AUTHORITY" }
     */
    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> changeUserRole(
            @PathVariable Long id,
            @RequestBody ChangeRoleRequest request) {
        try {
            User user = adminService.changeUserRole(id, request.getNewRole());
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Reset user password to default.
     * Sets mustChangePassword = true.
     *
     * POST /api/admin/users/{id}/reset-password
     */
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable Long id) {
        try {
            adminService.resetPasswordToDefault(id);
            return ResponseEntity.ok(
                    new SuccessResponse("Password reset to default. User must change password on next login.")
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Deactivate user account (soft delete).
     *
     * PUT /api/admin/users/{id}/deactivate
     */
    @PutMapping("/users/{id}/deactivate")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        try {
            adminService.deactivateUser(id);
            return ResponseEntity.ok(
                    new SuccessResponse("User deactivated successfully")
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Reactivate user account (undo soft delete).
     *
     * PUT /api/admin/users/{id}/reactivate
     */
    @PutMapping("/users/{id}/reactivate")
    public ResponseEntity<?> reactivateUser(@PathVariable Long id) {
        try {
            adminService.reactivateUser(id);
            return ResponseEntity.ok(
                    new SuccessResponse("User reactivated successfully")
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
}