package com.sums.university.service;

import com.sums.university.dto.auth.LecturerAccountForm;
import com.sums.university.entity.AccountActivationToken;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.AccountActivationTokenRepository;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class LecturerAccountService {

    private static final Logger log = LoggerFactory.getLogger(LecturerAccountService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountActivationTokenRepository activationTokenRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationEmailService emailService;

    public static class LecturerCreationResult {
        private final User user;
        private final String activationUrl;
        private final String rawToken;
        private final boolean emailDispatched;
        private final String message;

        public LecturerCreationResult(User user, String activationUrl, String rawToken, boolean emailDispatched, String message) {
            this.user = user;
            this.activationUrl = activationUrl;
            this.rawToken = rawToken;
            this.emailDispatched = emailDispatched;
            this.message = message;
        }

        public User getUser() {
            return user;
        }

        public String getActivationUrl() {
            return activationUrl;
        }

        public String getRawToken() {
            return rawToken;
        }

        public boolean isEmailDispatched() {
            return emailDispatched;
        }

        public String getMessage() {
            return message;
        }
    }

    public LecturerAccountService(UserRepository userRepository,
                                  RoleRepository roleRepository,
                                  AccountActivationTokenRepository activationTokenRepository,
                                  AuditLogRepository auditLogRepository,
                                  PasswordEncoder passwordEncoder,
                                  VerificationEmailService emailService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.activationTokenRepository = activationTokenRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public LecturerCreationResult createLecturerAccount(LecturerAccountForm form, String adminUsername) {
        String normalizedUsername = form.getUsername().trim().toLowerCase();
        String normalizedEmail = form.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("Username '" + normalizedUsername + "' is already in use");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Faculty email '" + normalizedEmail + "' is already in use");
        }

        // Server-side ROLE_LECTURER resolution
        Role lecturerRole = roleRepository.findByName("ROLE_LECTURER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer Role")));

        // Generate strong initial temporary secret (never stored in plaintext)
        String temporarySecret = RegistrationService.generateSecureToken();

        User lecturer = new User();
        lecturer.setUsername(normalizedUsername);
        lecturer.setEmail(normalizedEmail);
        lecturer.setDisplayName(form.getDisplayName().trim());
        lecturer.setPasswordHash(passwordEncoder.encode(temporarySecret));
        lecturer.setRole(lecturerRole);
        lecturer.setEnabled(true); // Enabled upon onboarding
        lecturer.setEmailVerified(true);
        lecturer.setAccountLocked(false);

        User savedLecturer = userRepository.save(lecturer);

        // Generate one-time activation token for password initial setup
        String rawToken = RegistrationService.generateSecureToken();
        String tokenHash = RegistrationService.hashToken(rawToken);

        AccountActivationToken token = new AccountActivationToken(
                savedLecturer,
                tokenHash,
                LocalDateTime.now().plusHours(48) // 48-hour onboarding window
        );
        activationTokenRepository.save(token);

        // Audit log
        auditLogRepository.save(new AuditLog(
                savedLecturer.getId(),
                adminUsername != null ? adminUsername : "ADMIN",
                "LECTURER_ACCOUNT_CREATED",
                "Administrator created faculty account for " + savedLecturer.getUsername() + " (" + form.getDepartment() + ")",
                "127.0.0.1"
        ));

        // Dispatch invitation email
        VerificationEmailService.DeliveryResult deliveryResult = emailService.sendLecturerActivationEmail(
                savedLecturer.getEmail(),
                savedLecturer.getDisplayName(),
                rawToken
        );

        log.info("Admin [{}] created lecturer account [{}]", adminUsername, savedLecturer.getUsername());

        return new LecturerCreationResult(
                savedLecturer,
                deliveryResult.getActivationUrl(),
                rawToken,
                deliveryResult.isDelivered(),
                deliveryResult.getMessage()
        );
    }
}
