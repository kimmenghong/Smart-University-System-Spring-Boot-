package com.sums.university.security;

import com.sums.university.entity.AuditLog;
import com.sums.university.repository.AuditLogRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final AuditLogRepository auditLogRepository;

    public CustomAccessDeniedHandler(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
                ? auth.getName()
                : "ANONYMOUS";

        try {
            AuditLog log = new AuditLog(
                    null,
                    username,
                    "SECURITY_ACCESS_DENIED",
                    "Blocked unauthorized access attempt to: " + request.getRequestURI(),
                    request.getRemoteAddr()
            );
            auditLogRepository.save(log);
        } catch (Exception ignored) {
            // Do not block error handling if audit logging fails
        }

        // Check if request is an API request
        String acceptHeader = request.getHeader("Accept");
        String uri = request.getRequestURI();
        boolean isApiRequest = (uri != null && (uri.startsWith("/api") || uri.contains("/api/")))
                || (acceptHeader != null && acceptHeader.contains(MediaType.APPLICATION_JSON_VALUE));

        if (isApiRequest) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Access denied: You do not possess the required permissions.\"}");
        } else {
            response.sendRedirect(request.getContextPath() + "/access-denied?uri=" + request.getRequestURI());
        }
    }
}
