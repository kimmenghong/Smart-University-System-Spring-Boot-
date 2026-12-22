package com.sums.university.security;

import com.sums.university.entity.AuditLog;
import com.sums.university.repository.AuditLogRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    public static final String LAST_USERNAME_KEY = "LAST_ATTEMPTED_USERNAME";
    private final AuditLogRepository auditLogRepository;

    public CustomAuthenticationFailureHandler(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String username = request.getParameter("username");
        if (username != null && !username.isBlank()) {
            request.getSession().setAttribute(LAST_USERNAME_KEY, username.trim());
        }

        String errorType = "bad_credentials";
        String logReason = "Invalid username or password";

        if (exception instanceof DisabledException) {
            errorType = "disabled";
            logReason = "Account is disabled";
        } else if (exception instanceof LockedException) {
            errorType = "locked";
            logReason = "Account is locked";
        }

        try {
            AuditLog log = new AuditLog(
                    null,
                    username != null ? username : "UNKNOWN",
                    "USER_LOGIN_FAILED",
                    logReason,
                    request.getRemoteAddr()
            );
            auditLogRepository.save(log);
        } catch (Exception ignored) {
            // Ignore audit log persistence errors during auth failure redirect
        }

        String redirectUrl = request.getContextPath() + "/login?error=" + URLEncoder.encode(errorType, StandardCharsets.UTF_8);
        response.sendRedirect(redirectUrl);
    }
}
