package com.sums.university.security;

import com.sums.university.entity.AuditLog;
import com.sums.university.repository.AuditLogRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final AuditLogRepository auditLogRepository;

    public CustomAuthenticationSuccessHandler(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        // Record audit log
        try {
            Long userId = null;
            if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
                userId = userDetails.getId();
            }
            AuditLog log = new AuditLog(
                    userId,
                    authentication.getName(),
                    "USER_LOGIN_SUCCESS",
                    "User signed in successfully",
                    request.getRemoteAddr()
            );
            auditLogRepository.save(log);
        } catch (Exception ignored) {
            // Do not block login redirect on audit logging failure
        }

        // Determine target URL based on user role
        String targetUrl = "/dashboard";
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_ADMIN".equals(role)) {
                targetUrl = "/admin/dashboard";
                break;
            } else if ("ROLE_LECTURER".equals(role)) {
                targetUrl = "/lecturer/dashboard";
                break;
            } else if ("ROLE_STUDENT".equals(role)) {
                targetUrl = "/dashboard";
                break;
            }
        }

        response.sendRedirect(request.getContextPath() + targetUrl);
    }
}
