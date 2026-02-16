package com.example.campuspulse.service;

import com.example.campuspulse.model.User;
import com.example.campuspulse.model.UserRole;
import com.example.campuspulse.repository.UserRepository;
import com.example.campuspulse.util.EmailValidator;
import com.example.campuspulse.util.PasswordValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for admin user management operations.
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentParserService studentParserService;

    @Autowired
    public AdminService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        StudentParserService studentParserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentParserService = studentParserService;
    }

    /**
     * Create a single user (auto-detect role: STUDENT or EVENT_COORDINATOR)
     */
    @Transactional
    public User createUser(String email, Long createdBy) {
        // Validate email
        EmailValidator.validate(email);

        // Check duplicate
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists: " + email);
        }

        // Generate default password
        String defaultPassword = EmailValidator.getDefaultPassword(email);
        String hashedPassword = passwordEncoder.encode(defaultPassword);

        // Auto-detect role
        UserRole role;
        if (studentParserService.isStudentEmail(email)) {
            role = UserRole.STUDENT;
        } else {
            role = UserRole.EVENT_COORDINATOR;
        }

        // Create user
        User user = new User(email, hashedPassword, role);
        user.setMustChangePassword(true);
        user.setCreatedBy(createdBy);

        // If student, parse data
        if (role == UserRole.STUDENT) {
            studentParserService.parseAndFillStudentData(user);
        }

        User savedUser = userRepository.save(user);

        System.out.println("✅ User created: " + email + " (Role: " + role + ")");
        System.out.println("   Default password: " + defaultPassword);

        return savedUser;
    }

    /**
     * Create an admin user (role = SYSTEM_ADMIN)
     */
    @Transactional
    public User createAdmin(String email, Long createdBy) {
        // Validate email
        EmailValidator.validate(email);

        // Check duplicate
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists: " + email);
        }

        // Check not student email
        if (studentParserService.isStudentEmail(email)) {
            throw new RuntimeException(
                    "Cannot create admin with student email pattern. " +
                            "Student emails are auto-assigned STUDENT role."
            );
        }

        // Generate default password
        String defaultPassword = EmailValidator.getDefaultPassword(email);
        String hashedPassword = passwordEncoder.encode(defaultPassword);

        // Create admin user
        User user = new User(email, hashedPassword, UserRole.SYSTEM_ADMIN);
        user.setMustChangePassword(true);
        user.setCreatedBy(createdBy);

        User savedUser = userRepository.save(user);

        System.out.println("✅ Admin created: " + email);
        System.out.println("   Default password: " + defaultPassword);

        return savedUser;
    }

    /**
     * Get all users (paginated)
     */
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Get user by ID
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
    }

    /**
     * Promote/demote user role
     */
    @Transactional
    public User changeUserRole(Long userId, UserRole newRole) {
        User user = getUserById(userId);

        // Validate: Can't change student to non-student if has student data
        if (user.getRole() == UserRole.STUDENT && newRole != UserRole.STUDENT) {
            // Allow promotion but keep student data
            System.out.println("⚠️  Promoting student to " + newRole + ", keeping student data");
        }

        // Validate: Can't make student email non-student
        if (studentParserService.isStudentEmail(user.getEmail()) &&
                newRole == UserRole.SYSTEM_ADMIN) {
            throw new RuntimeException(
                    "Cannot promote student email to SYSTEM_ADMIN. " +
                            "Only FACULTY_AUTHORITY allowed for student patterns."
            );
        }

        user.setRole(newRole);
        User updated = userRepository.save(user);

        System.out.println("✅ Role changed: " + user.getEmail() + " → " + newRole);

        return updated;
    }

    /**
     * Reset user password to default (email prefix)
     */
    @Transactional
    public void resetPasswordToDefault(Long userId) {
        User user = getUserById(userId);

        // Generate default password
        String defaultPassword = EmailValidator.getDefaultPassword(user.getEmail());
        String hashedPassword = passwordEncoder.encode(defaultPassword);

        user.setPassword(hashedPassword);
        user.setMustChangePassword(true);  // Force password change
        user.setLastPasswordChange(LocalDateTime.now());

        userRepository.save(user);

        System.out.println("✅ Password reset to default: " + user.getEmail());
        System.out.println("   Default password: " + defaultPassword);
        System.out.println("   must_change_password: true");
    }

    /**
     * Deactivate user (soft delete)
     */
    @Transactional
    public void deactivateUser(Long userId) {
        User user = getUserById(userId);

        if (!user.isActive()) {
            throw new RuntimeException("User is already deactivated");
        }

        user.deactivate();
        userRepository.save(user);

        System.out.println("✅ User deactivated: " + user.getEmail());
    }

    /**
     * Reactivate user (undo soft delete)
     */
    @Transactional
    public void reactivateUser(Long userId) {
        User user = getUserById(userId);

        if (user.isActive()) {
            throw new RuntimeException("User is already active");
        }

        user.reactivate();
        userRepository.save(user);

        System.out.println("✅ User reactivated: " + user.getEmail());
    }
}