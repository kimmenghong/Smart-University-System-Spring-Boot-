package com.sums.university.dto.auth;

import com.sums.university.entity.User;
import java.time.LocalDateTime;

/**
 * Data Transfer Object representing an authenticated user session.
 * Excludes sensitive fields like passwordHash to prevent credential exposure.
 */
public class AuthenticatedUserDTO {

    private final Long id;
    private final String username;
    private final String email;
    private final String displayName;
    private final String roleName;
    private final Long studentId;
    private final String studentCode;
    private final boolean enabled;
    private final boolean accountLocked;
    private final LocalDateTime createdAt;

    public AuthenticatedUserDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.displayName = user.getDisplayName();
        this.roleName = user.getRole() != null ? user.getRole().getName() : "ROLE_STUDENT";
        this.studentId = user.getStudent() != null ? user.getStudent().getId() : null;
        this.studentCode = user.getStudent() != null ? user.getStudent().getStudentCode() : null;
        this.enabled = user.isEnabled();
        this.accountLocked = user.isAccountLocked();
        this.createdAt = user.getCreatedAt();
    }

    public Long getId() {
        return id;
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

    public String getRoleName() {
        return roleName;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
