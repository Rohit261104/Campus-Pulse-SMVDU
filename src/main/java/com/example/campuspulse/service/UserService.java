package com.example.campuspulse.service;

import com.example.campuspulse.model.User;
import com.example.campuspulse.model.UserRole;
import com.example.campuspulse.repository.UserRepository;
import com.example.campuspulse.util.PasswordValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * This class contains all the BUSINESS LOGIC for user operations.
 * Think of it as the "chef" who follows recipes.
 *
 * @Service tells Spring: "This is a service bean, manage it for me"
 */
@Service
public class UserService {

    // Dependencies (ingredients the chef needs)
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentParserService studentParserService;  // NEW

    /**
     * Constructor injection - Spring automatically provides these.
     *
     * @Autowired tells Spring: "Inject these dependencies"
     * (actually optional in new Spring, constructor injection is auto-detected)
     */
    @Autowired
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       StudentParserService studentParserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentParserService = studentParserService;  // NEW
    }

    /**
     * Create a new user account.
     *
     * Steps:
     * 1. Check if email already exists
     * 2. Hash the password (security!)
     * 3. Create user object
     * 4. Save to database
     * 5. Return the saved user
     */
    public User createUser(String email, String password, UserRole role) {
        // Step 1: Validation
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists: " + email);
        }

        // Step 2: Hash password
        String hashedPassword = passwordEncoder.encode(password);

        // Step 3: Create user
        User user = new User(email, hashedPassword, role);

        // NEW: If student email, parse and fill data
        if (studentParserService.isStudentEmail(email)) {
            user.setRole(UserRole.STUDENT);
            studentParserService.parseAndFillStudentData(user);
        }

        // Step 4: Save to database
        User savedUser = userRepository.save(user);

        // Step 5: Return
        return savedUser;
    }

    /**
     * Login - verify email and password.
     *
     * Steps:
     * 1. Find user by email
     * 2. If not found → throw error
     * 3. Check if account is enabled
     * 4. Verify password (BCrypt comparison)
     * 5. If correct → return user
     */
    public User login(String email, String password) {
        // Step 1 & 2: Find user or throw error
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Step 3: Check if account is active (enabled AND not soft deleted)
        if (!user.isActive()) {
            throw new RuntimeException("Account is disabled or deactivated");
        }

        // Step 4: Verify password
        // passwordEncoder.matches() compares plain text with hash
        boolean passwordMatches = passwordEncoder.matches(password, user.getPassword());
        if (!passwordMatches) {
            throw new RuntimeException("Invalid password");
        }

        // Step 5: NEW - Block login if must change password
        if (user.getMustChangePassword()) {
            throw new RuntimeException(
                    "You must change your default password before logging in. " +
                            "Use POST /api/auth/change-password with your default password."
            );
        }

        // Step 6: Return user
        return user;
    }

    /**
     * Change user password.
     *
     * Steps:
     * 1. Find user
     * 2. Verify old password
     * 3. Hash new password
     * 4. Update and save
     */
    public void changePassword(String email, String oldPassword, String newPassword) {
        // Find user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        // NEW: Validate new password complexity
        PasswordValidator.validate(newPassword);

        // Hash new password
        String hashedPassword = passwordEncoder.encode(newPassword);

        // Update
        user.setPassword(hashedPassword);

        // NEW: Clear the forced change flag
        user.setMustChangePassword(false);

        // NEW: Track when password was changed
        user.setLastPasswordChange(LocalDateTime.now());

        // Save
        userRepository.save(user);
    }
}