package com.sums.university.service;

import com.sums.university.dto.account.AccountForm;
import com.sums.university.dto.account.AccountSummaryDTO;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(UserRepository userRepository,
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
    public Page<AccountSummaryDTO> searchUsers(String query, String roleFilter, Pageable pageable) {
        Page<User> userPage;
        if (query != null && !query.trim().isEmpty()) {
            userPage = userRepository.searchUsers(query.trim(), pageable);
        } else if (roleFilter != null && !roleFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(roleFilter)) {
            userPage = userRepository.findByRoleName(roleFilter.trim(), pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        List<AccountSummaryDTO> dtos = userPage.getContent().stream()
                .map(AccountSummaryDTO::new)
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, userPage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Optional<AccountSummaryDTO> getUserSummaryById(Long id) {
        return userRepository.findById(id).map(AccountSummaryDTO::new);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<AccountForm> getAccountFormById(Long id) {
        return userRepository.findById(id).map(AccountForm::new);
    }

    public AccountSummaryDTO createUser(AccountForm form, String adminUsername) {
        String normalizedUsername = form.getUsername().trim().toLowerCase();
        String normalizedEmail = form.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("Username '" + form.getUsername() + "' is already in use");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email '" + form.getEmail() + "' is already registered");
        }
        if (form.getPassword() == null || form.getPassword().trim().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }

        Role role = roleRepository.findByName(form.getRoleName())
                .orElseThrow(() -> new IllegalArgumentException("Invalid role selected: " + form.getRoleName()));

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setDisplayName(form.getDisplayName() != null ? form.getDisplayName().trim() : normalizedUsername);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(role);
        user.setEnabled(form.isEnabled());
        user.setAccountLocked(form.isAccountLocked());
        user.setEmailVerified(form.isEmailVerified());

        if (form.getStudentId() != null && "ROLE_STUDENT".equals(role.getName())) {
            studentRepository.findById(form.getStudentId()).ifPresent(user::setStudent);
        }

        User saved = userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                null,
                adminUsername,
                "USER_CREATED",
                "Administrator created account '" + saved.getUsername() + "' with role " + role.getName(),
                "127.0.0.1"
        ));

        return new AccountSummaryDTO(saved);
    }

    public AccountSummaryDTO updateUser(Long id, AccountForm form, String adminUsername) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        String normalizedEmail = form.getEmail().trim().toLowerCase();
        if (!normalizedEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email '" + form.getEmail() + "' is already in use by another account");
        }

        // Check if editing role affects last active administrator
        if (user.getRole() != null && "ROLE_ADMIN".equals(user.getRole().getName())
                && !user.getRole().getName().equals(form.getRoleName())) {
            checkLastActiveAdminProtection(user.getId(), "change the role of");
        }

        Role role = roleRepository.findByName(form.getRoleName())
                .orElseThrow(() -> new IllegalArgumentException("Invalid role selected: " + form.getRoleName()));

        user.setEmail(normalizedEmail);
        if (form.getDisplayName() != null && !form.getDisplayName().isBlank()) {
            user.setDisplayName(form.getDisplayName().trim());
        }
        user.setRole(role);
        user.setEnabled(form.isEnabled());
        user.setAccountLocked(form.isAccountLocked());
        user.setEmailVerified(form.isEmailVerified());

        // Update password only if provided
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().trim().length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters long");
            }
            user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }

        // Student linking
        if ("ROLE_STUDENT".equals(role.getName())) {
            if (form.getStudentId() != null) {
                studentRepository.findById(form.getStudentId()).ifPresent(user::setStudent);
            } else {
                user.setStudent(null);
            }
        } else {
            user.setStudent(null);
        }

        User saved = userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                adminUsername,
                "USER_UPDATED",
                "Administrator updated account details for '" + saved.getUsername() + "'",
                "127.0.0.1"
        ));

        return new AccountSummaryDTO(saved);
    }

    public void enableUser(Long targetUserId, Long currentAdminId, String adminUsername) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));

        user.setEnabled(true);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                currentAdminId,
                adminUsername,
                "USER_ENABLED",
                "Administrator enabled account '" + user.getUsername() + "'",
                "127.0.0.1"
        ));
    }

    public void disableUser(Long targetUserId, Long currentAdminId, String adminUsername) {
        if (targetUserId.equals(currentAdminId)) {
            throw new IllegalStateException("Security Protection: You cannot disable your own active administrator account.");
        }

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));

        if (user.getRole() != null && "ROLE_ADMIN".equals(user.getRole().getName())) {
            checkLastActiveAdminProtection(targetUserId, "disable");
        }

        user.setEnabled(false);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                currentAdminId,
                adminUsername,
                "USER_DISABLED",
                "Administrator disabled account '" + user.getUsername() + "'",
                "127.0.0.1"
        ));
    }

    public void lockUser(Long targetUserId, Long currentAdminId, String adminUsername) {
        if (targetUserId.equals(currentAdminId)) {
            throw new IllegalStateException("Security Protection: You cannot lock your own active administrator account.");
        }

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));

        if (user.getRole() != null && "ROLE_ADMIN".equals(user.getRole().getName())) {
            checkLastActiveAdminProtection(targetUserId, "lock");
        }

        user.setAccountLocked(true);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                currentAdminId,
                adminUsername,
                "USER_LOCKED",
                "Administrator locked account '" + user.getUsername() + "'",
                "127.0.0.1"
        ));
    }

    public void unlockUser(Long targetUserId, Long currentAdminId, String adminUsername) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));

        user.setAccountLocked(false);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                currentAdminId,
                adminUsername,
                "USER_UNLOCKED",
                "Administrator unlocked account '" + user.getUsername() + "'",
                "127.0.0.1"
        ));
    }

    private void checkLastActiveAdminProtection(Long targetUserId, String actionName) {
        long activeAdminCount = userRepository.findAll().stream()
                .filter(u -> u.getRole() != null && "ROLE_ADMIN".equals(u.getRole().getName()))
                .filter(u -> u.isEnabled() && !u.isAccountLocked())
                .count();

        if (activeAdminCount <= 1) {
            throw new IllegalStateException("Last Active Administrator Protection: Cannot " + actionName +
                    " the only remaining active administrator account in the university system.");
        }
    }
}
