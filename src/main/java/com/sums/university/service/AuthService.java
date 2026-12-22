package com.sums.university.service;

import com.sums.university.dto.auth.RegistrationForm;
import com.sums.university.entity.AccountActivationToken;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.PasswordResetToken;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AccountActivationTokenRepository;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.PasswordResetTokenRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthService.class);

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private org.springframework.mail.javamail.JavaMailSender mailSender;
    @org.springframework.beans.factory.annotation.Value("${sums.mail.from:no-reply@sums.edu.kh}")
    private String mailFrom;
    @org.springframework.beans.factory.annotation.Value("${sums.mail.app-url:http://localhost:8080}")
    private String appUrl;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final AccountActivationTokenRepository activationTokenRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       StudentRepository studentRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       AccountActivationTokenRepository activationTokenRepository,
                       AuditLogRepository auditLogRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.activationTokenRepository = activationTokenRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static String hashToken(String rawToken) {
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

    public String registerStudent(RegistrationForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("Username '" + form.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("Email '" + form.getEmail() + "' is already registered");
        }

        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_STUDENT", "Student Role")));

        User user = new User();
        user.setUsername(form.getUsername().trim().toLowerCase());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setDisplayName(form.getDisplayName().trim());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(studentRole);
        user.setEnabled(false); // Requires activation
        user.setAccountLocked(false);

        // Academic profile linking requires the administrative workflow.

        User savedUser = userRepository.save(user);

        // Generate activation token
        String rawToken = UUID.randomUUID().toString();
        String hashedToken = hashToken(rawToken);
        AccountActivationToken activationToken = new AccountActivationToken(
                savedUser,
                hashedToken,
                LocalDateTime.now().plusHours(24)
        );
        activationTokenRepository.save(activationToken);

        auditLogRepository.save(new AuditLog(
                savedUser.getId(),
                savedUser.getUsername(),
                "USER_REGISTERED",
                "New student registered pending activation: " + savedUser.getUsername(),
                "127.0.0.1"
        ));

        return rawToken;
    }

    public boolean activateAccount(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }

        String hashedToken = hashToken(rawToken.trim());
        Optional<AccountActivationToken> tokenOpt = activationTokenRepository.findByTokenHash(hashedToken);
        if (tokenOpt.isEmpty()) {
            return false;
        }

        AccountActivationToken token = tokenOpt.get();
        if (token.isExpired() || token.isUsed()) {
            return false;
        }

        User user = token.getUser();
        user.setEnabled(true);
        token.setUsedAt(LocalDateTime.now());
        userRepository.save(user);
        activationTokenRepository.save(token);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                user.getUsername(),
                "ACCOUNT_ACTIVATED",
                "User account activated via token: " + user.getUsername(),
                "127.0.0.1"
        ));

        return true;
    }

    public Optional<String> createPasswordResetRequest(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }

        Optional<User> userOpt = userRepository.findByUsernameOrEmail(identifier.trim());
        if (userOpt.isEmpty()) {
            // Return empty to prevent username/email enumeration
            return Optional.empty();
        }

        User user = userOpt.get();
        passwordResetTokenRepository.deleteByUser(user);

        String rawToken = UUID.randomUUID().toString();
        String hashedToken = hashToken(rawToken);

        PasswordResetToken token = new PasswordResetToken(
                user,
                hashedToken,
                LocalDateTime.now().plusMinutes(30)
        );
        passwordResetTokenRepository.save(token);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                user.getUsername(),
                "PASSWORD_RESET_REQUESTED",
                "Password reset token requested for " + user.getUsername(),
                "127.0.0.1"
        ));

        if (mailSender != null) {
            org.springframework.mail.SimpleMailMessage message = new org.springframework.mail.SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(user.getEmail());
            message.setSubject("SUMS password reset");
            message.setText("Reset your password within 30 minutes: " + appUrl + "/reset-password?token=" + rawToken);
            try {
                mailSender.send(message);
            } catch (org.springframework.mail.MailException ex) {
                log.warn("Password reset email delivery failed; check SMTP configuration.");
            }
        }
        return Optional.of(rawToken);
    }

    @Transactional(readOnly = true)
    public boolean isResetTokenValid(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }
        String hashedToken = hashToken(rawToken.trim());
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByTokenHash(hashedToken);
        return tokenOpt.isPresent() && !tokenOpt.get().isExpired() && !tokenOpt.get().isUsed();
    }

    public boolean resetPassword(String rawToken, String newPassword, String confirmPassword) {
        if (rawToken == null || rawToken.isBlank()) return false;
        if (newPassword == null || newPassword.length() < 8 || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must contain at least 8 characters and at most 72 UTF-8 bytes.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        String hashedToken = hashToken(rawToken.trim());
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByTokenHash(hashedToken);
        if (tokenOpt.isEmpty()) {
            return false;
        }

        PasswordResetToken token = tokenOpt.get();
        if (token.isExpired() || token.isUsed()) {
            return false;
        }

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        token.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        passwordResetTokenRepository.save(token);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                user.getUsername(),
                "PASSWORD_RESET_SUCCESS",
                "Password reset successfully for " + user.getUsername(),
                "127.0.0.1"
        ));

        return true;
    }
}
