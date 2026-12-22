package com.sums.university.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

@Service
public class VerificationEmailService {

    private static final Logger log = LoggerFactory.getLogger(VerificationEmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${sums.mail.from:no-reply@sums.edu.kh}")
    private String fromEmail;

    @Value("${sums.mail.app-url:http://localhost:8080}")
    private String appUrl;

    @Value("${spring.mail.host:localhost}")
    private String smtpHost;

    public static class DeliveryResult {
        private final boolean delivered;
        private final String message;
        private final String activationUrl;
        private final String rawToken;

        public DeliveryResult(boolean delivered, String message, String activationUrl, String rawToken) {
            this.delivered = delivered;
            this.message = message;
            this.activationUrl = activationUrl;
            this.rawToken = rawToken;
        }

        public boolean isDelivered() {
            return delivered;
        }

        public String getMessage() {
            return message;
        }

        public String getActivationUrl() {
            return activationUrl;
        }

        public String getRawToken() {
            return rawToken;
        }
    }

    public VerificationEmailService(@Autowired(required = false) JavaMailSender mailSender,
                                    TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public DeliveryResult sendVerificationEmail(String toEmail, String recipientName, String rawToken) {
        String activationUrl = buildActivationUrl(rawToken);

        // Check if SMTP is configured for actual outbound sending
        if (mailSender == null || isLocalOrPlaceholderSmtp()) {
            log.info("Verification email delivery unavailable: SMTP is not configured.");
            return new DeliveryResult(
                    false,
                    "SMTP email delivery is unconfigured in this local environment. A development activation link is provided below.",
                    activationUrl,
                    rawToken
            );
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            Context context = new Context();
            context.setVariable("recipientName", recipientName);
            context.setVariable("activationUrl", activationUrl);
            context.setVariable("token", rawToken);

            String htmlBody = templateEngine.process("emails/verification-email", context);

            helper.setTo(toEmail);
            helper.setFrom(fromEmail);
            helper.setSubject("Verify Your Smart University (SUMS) Account");
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("Verification email successfully dispatched to [{}] via SMTP", toEmail);
            return new DeliveryResult(true, "Verification email sent to " + toEmail, activationUrl, rawToken);

        } catch (Exception ex) {
            log.warn("Failed to dispatch verification email to [{}]: {}", toEmail, ex.getMessage());
            return new DeliveryResult(
                    false,
                    "Could not deliver email via SMTP (" + ex.getMessage() + "). Please use the link below.",
                    activationUrl,
                    rawToken
            );
        }
    }

    public DeliveryResult sendLecturerActivationEmail(String toEmail, String recipientName, String rawToken) {
        String setupUrl = appUrl + "/activate?token=" + rawToken;

        if (mailSender == null || isLocalOrPlaceholderSmtp()) {
            log.info("Faculty activation email delivery unavailable: SMTP is not configured.");
            return new DeliveryResult(
                    false,
                    "SMTP email delivery is unconfigured in this environment. Faculty activation link generated below.",
                    setupUrl,
                    rawToken
            );
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            Context context = new Context();
            context.setVariable("recipientName", recipientName);
            context.setVariable("activationUrl", setupUrl);
            context.setVariable("token", rawToken);

            String htmlBody = templateEngine.process("emails/verification-email", context);

            helper.setTo(toEmail);
            helper.setFrom(fromEmail);
            helper.setSubject("Faculty Account Activation — Smart University System");
            helper.setText(htmlBody, true);

            mailSender.send(message);
            return new DeliveryResult(true, "Faculty onboarding email sent to " + toEmail, setupUrl, rawToken);
        } catch (Exception ex) {
            log.warn("Failed to dispatch faculty activation email to [{}]: {}", toEmail, ex.getMessage());
            return new DeliveryResult(
                    false,
                    "Could not deliver faculty activation email via SMTP (" + ex.getMessage() + ").",
                    setupUrl,
                    rawToken
            );
        }
    }

    public String buildActivationUrl(String rawToken) {
        return appUrl + "/activate?token=" + rawToken;
    }

    private boolean isLocalOrPlaceholderSmtp() {
        return smtpHost == null || smtpHost.isBlank() || "localhost".equalsIgnoreCase(smtpHost) || "127.0.0.1".equals(smtpHost);
    }
}
