package com.sums.university.service;

import com.sums.university.dto.auth.CreateUserForm;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserAccountService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserRepository userRepository,
                              RoleRepository roleRepository,
                              StudentRepository studentRepository,
                              AuditLogRepository auditLogRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public List<User> searchUsers(String query) {
        if (query == null || query.isBlank()) {
            return getAllUsers();
        }
        return userRepository.searchUsers(query.trim());
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User createUser(CreateUserForm form, String adminUsername) {
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("Username '" + form.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("Email '" + form.getEmail() + "' is already registered");
        }

        Role role = roleRepository.findByName(form.getRoleName())
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + form.getRoleName()));

        User user = new User();
        user.setUsername(form.getUsername().trim().toLowerCase());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setDisplayName(form.getDisplayName().trim());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(role);
        user.setEnabled(true);
        user.setAccountLocked(false);

        if (form.getStudentId() != null) {
            Optional<Student> studentOpt = studentRepository.findById(form.getStudentId());
            studentOpt.ifPresent(user::setStudent);
        }

        User saved = userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                null,
                adminUsername,
                "USER_CREATED_BY_ADMIN",
                "Admin created user '" + saved.getUsername() + "' with role " + role.getName(),
                "127.0.0.1"
        ));

        return saved;
    }

    public void toggleUserEnabled(Long targetUserId, Long currentAdminId, String adminUsername) {
        if (targetUserId.equals(currentAdminId)) {
            throw new IllegalStateException("Security protection: You cannot disable your own active administrator account.");
        }

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));

        user.setEnabled(!user.isEnabled());
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                currentAdminId,
                adminUsername,
                user.isEnabled() ? "USER_ENABLED" : "USER_DISABLED",
                "User account '" + user.getUsername() + "' status changed to: " + (user.isEnabled() ? "ENABLED" : "DISABLED"),
                "127.0.0.1"
        ));
    }

    public void toggleUserLocked(Long targetUserId, Long currentAdminId, String adminUsername) {
        if (targetUserId.equals(currentAdminId)) {
            throw new IllegalStateException("Security protection: You cannot lock your own active administrator account.");
        }

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));

        user.setAccountLocked(!user.isAccountLocked());
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                currentAdminId,
                adminUsername,
                user.isAccountLocked() ? "USER_LOCKED" : "USER_UNLOCKED",
                "User account '" + user.getUsername() + "' lock status changed to: " + (user.isAccountLocked() ? "LOCKED" : "UNLOCKED"),
                "127.0.0.1"
        ));
    }

    public void changePassword(Long userId, String currentPassword, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New passwords do not match");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password does not match our records");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                userId,
                user.getUsername(),
                "PASSWORD_CHANGED",
                "User updated their account password",
                "127.0.0.1"
        ));
    }

    public void updateProfile(Long userId, String displayName, String email) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (email != null && !email.trim().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(email.trim().toLowerCase())) {
                throw new IllegalArgumentException("Email '" + email + "' is already in use by another account");
            }
            user.setEmail(email.trim().toLowerCase());
        }

        if (displayName != null && !displayName.isBlank()) {
            user.setDisplayName(displayName.trim());
        }

        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                userId,
                user.getUsername(),
                "PROFILE_UPDATED",
                "User updated their personal profile details",
                "127.0.0.1"
        ));
    }
}
