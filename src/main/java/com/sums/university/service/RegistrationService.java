package com.sums.university.service;

import com.sums.university.dto.auth.RegistrationForm;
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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@Transactional
public class RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountActivationTokenRepository activationTokenRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationEmailService emailService;

    public static class RegistrationResult {
        private final Long userId;
        private final String username;
        private final String email;
        private final String displayName;
        private final VerificationEmailService.DeliveryResult deliveryResult;

        public RegistrationResult(Long userId, String username, String email, String displayName,
                                  VerificationEmailService.DeliveryResult deliveryResult) {
            this.userId = userId;
            this.username = username;
            this.email = email;
            this.displayName = displayName;
            this.deliveryResult = deliveryResult;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public String getDisplayName() {
            return displayName;
        }

        public VerificationEmailService.DeliveryResult getDeliveryResult() {
            return deliveryResult;
        }

        public String getActivationToken() {
            return deliveryResult != null ? deliveryResult.getRawToken() : null;
        }

        public String getActivationUrl() {
            return deliveryResult != null ? deliveryResult.getActivationUrl() : null;
        }
    }

    public RegistrationService(UserRepository userRepository,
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

    public static String generateSecureToken() {
        byte[] randomBytes = new byte[32]; // 256 bits of entropy
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    public static String hashToken(String rawToken) {
        if (rawToken == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    public RegistrationResult registerStudent(RegistrationForm form) {
        // 1. Authoritative Validation
        if (!form.isAgreeTerms()) {
            throw new IllegalArgumentException("You must accept the Terms of Service and Privacy Policy");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (form.getPassword().length() < 12) {
            throw new IllegalArgumentException("Password must be at least 12 characters long");
        }
        if (form.getPassword().length() > 72) {
            throw new IllegalArgumentException("Password exceeds maximum supported length (72 characters)");
        }

        // 2. Normalization
        String normalizedUsername = form.getUsername().trim().toLowerCase();
        String normalizedEmail = form.getEmail().trim().toLowerCase();
        String displayName = form.getDisplayName();

        // 3. Uniqueness Checks
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("Username '" + normalizedUsername + "' is already registered");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email address '" + normalizedEmail + "' is already registered");
        }

        // 4. Resolve Trusted ROLE_STUDENT
        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_STUDENT", "Student Role")));

        // 5. Construct User - Disabled, Unverified, No Auto-linked Student Profile
        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setDisplayName(displayName);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(studentRole);
        user.setEnabled(false); // Disabled until activation
        user.setEmailVerified(false); // Email unverified
        user.setAccountLocked(false);
        user.setStudent(null); // CRITICAL: Never auto-link student profile on public registration!

        User savedUser = userRepository.save(user);

        // 6. Generate 256-bit cryptographically secure activation token
        String rawToken = generateSecureToken();
        String tokenHash = hashToken(rawToken);

        AccountActivationToken activationToken = new AccountActivationToken(
                savedUser,
                tokenHash,
                LocalDateTime.now().plusHours(24) // 24-hour expiration
        );
        activationTokenRepository.save(activationToken);

        // 7. Audit log (never logging passwords or raw tokens)
        auditLogRepository.save(new AuditLog(
                savedUser.getId(),
                savedUser.getUsername(),
                "STUDENT_REGISTRATION_SUBMITTED",
                "Student account registered pending email activation: " + savedUser.getUsername(),
                "127.0.0.1"
        ));

        // 8. Dispatch Email
        VerificationEmailService.DeliveryResult deliveryResult = emailService.sendVerificationEmail(
                savedUser.getEmail(),
                savedUser.getDisplayName(),
                rawToken
        );

        return new RegistrationResult(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getDisplayName(),
                deliveryResult
        );
    }
}
