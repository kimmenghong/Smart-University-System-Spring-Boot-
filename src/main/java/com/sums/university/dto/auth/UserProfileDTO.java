package com.sums.university.dto.auth;

import com.sums.university.entity.User;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for rendering and editing user profile pages safely.
 */
public class UserProfileDTO {

    private final Long id;
    private final String username;
    private final String email;
    private final String displayName;
    private final String roleName;
    private final String roleDescription;
    private final Long studentId;
    private final String studentCode;
    private final String studentPhone;
    private final LocalDateTime createdAt;

    public UserProfileDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.displayName = user.getDisplayName();
        this.roleName = user.getRole() != null ? user.getRole().getName() : "ROLE_STUDENT";
        this.roleDescription = user.getRole() != null ? user.getRole().getDescription() : "Standard User";
        this.studentId = user.getStudent() != null ? user.getStudent().getId() : null;
        this.studentCode = user.getStudent() != null ? user.getStudent().getStudentCode() : null;
        this.studentPhone = user.getStudent() != null ? user.getStudent().getPhone() : null;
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

    public String getRoleDescription() {
        return roleDescription;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public String getStudentPhone() {
        return studentPhone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
