package com.sums.university.service;

import com.sums.university.dto.auth.AccountActivationResultDTO;
import com.sums.university.entity.AccountActivationToken;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.User;
import com.sums.university.repository.AccountActivationTokenRepository;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class AccountActivationService {

    private static final Logger log = LoggerFactory.getLogger(AccountActivationService.class);
    private static final int RESEND_COOLDOWN_SECONDS = 60; // 60s cooldown against email flooding

    private final AccountActivationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final VerificationEmailService emailService;

    public AccountActivationService(AccountActivationTokenRepository tokenRepository,
                                    UserRepository userRepository,
                                    AuditLogRepository auditLogRepository,
                                    VerificationEmailService emailService) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.emailService = emailService;
    }

    public AccountActivationResultDTO activateAccount(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return AccountActivationResultDTO.invalid();
        }

        String tokenHash = RegistrationService.hashToken(rawToken.trim());
        Optional<AccountActivationToken> tokenOpt = tokenRepository.findByTokenHash(tokenHash);

        if (tokenOpt.isEmpty()) {
            return AccountActivationResultDTO.invalid();
        }

        AccountActivationToken token = tokenOpt.get();

        if (token.isUsed()) {
            return AccountActivationResultDTO.alreadyUsed();
        }

        if (token.isExpired()) {
            return AccountActivationResultDTO.expired();
        }

        User user = token.getUser();
        user.setEmailVerified(true);
        user.setEnabled(true);
        token.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        tokenRepository.save(token);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                user.getUsername(),
                "ACCOUNT_ACTIVATED",
                "User account successfully verified and activated: " + user.getUsername(),
                "127.0.0.1"
        ));

        log.info("User [{}] successfully activated account via token", user.getUsername());
        return AccountActivationResultDTO.success(user.getUsername(), user.getEmail());
    }

    public VerificationEmailService.DeliveryResult resendVerificationEmail(String email) {
        if (email == null || email.isBlank()) {
            return new VerificationEmailService.DeliveryResult(
                    false,
                    "Please provide a valid email address.",
                    null,
                    null
            );
        }

        String normalizedEmail = email.trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);

        if (userOpt.isEmpty()) {
            // Anti-enumeration: Return generic message without leaking account existence
            log.info("Resend verification requested for non-existent email: [{}]", normalizedEmail);
            return new VerificationEmailService.DeliveryResult(
                    true,
                    "If an unverified account is registered with this email, a verification link has been dispatched.",
                    null,
                    null
            );
        }

        User user = userOpt.get();

        if (user.isEmailVerified() && user.isEnabled()) {
            // Already verified: return message directing user to login
            return new VerificationEmailService.DeliveryResult(
                    true,
                    "This account is already verified. You may sign in directly.",
                    null,
                    null
            );
        }

        // Rate limiting: check cooldown on most recent token
        Optional<AccountActivationToken> latestTokenOpt = tokenRepository.findTopByUserOrderByCreatedAtDesc(user);
        if (latestTokenOpt.isPresent()) {
            LocalDateTime lastSent = latestTokenOpt.get().getCreatedAt();
            if (lastSent.plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(LocalDateTime.now())) {
                log.warn("Rate limit triggered for user [{}] resending verification token", user.getUsername());
                throw new IllegalStateException("Please wait " + RESEND_COOLDOWN_SECONDS + " seconds before requesting another verification email.");
            }
        }

        // Generate new token & invalidate previous tokens
        tokenRepository.deleteByUser(user);

        String rawToken = RegistrationService.generateSecureToken();
        String tokenHash = RegistrationService.hashToken(rawToken);

        AccountActivationToken newToken = new AccountActivationToken(
                user,
                tokenHash,
                LocalDateTime.now().plusHours(24)
        );
        tokenRepository.save(newToken);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                user.getUsername(),
                "ACTIVATION_EMAIL_RESENT",
                "New activation token requested for: " + user.getUsername(),
                "127.0.0.1"
        ));

        return emailService.sendVerificationEmail(user.getEmail(), user.getDisplayName(), rawToken);
    }
}
