package com.sums.university.dto.account;

import com.sums.university.entity.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AccountSummaryDTO {

    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String roleName;
    private String roleDescription;
    private boolean enabled;
    private boolean emailVerified;
    private boolean accountLocked;
    private Long linkedStudentId;
    private String linkedStudentCode;
    private String linkedStudentName;
    private String linkedProfileType; // "STUDENT", "LECTURER", "ADMIN", "NONE"
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String formattedCreatedAt;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    public AccountSummaryDTO() {}

    public AccountSummaryDTO(User user) {
        if (user != null) {
            this.id = user.getId();
            this.username = user.getUsername();
            this.email = user.getEmail();
            this.displayName = user.getDisplayName();
            this.enabled = user.isEnabled();
            this.emailVerified = user.isEmailVerified();
            this.accountLocked = user.isAccountLocked();
            this.createdAt = user.getCreatedAt();
            this.updatedAt = user.getUpdatedAt();
            if (this.createdAt != null) {
                this.formattedCreatedAt = this.createdAt.format(FORMATTER);
            }

            if (user.getRole() != null) {
                this.roleName = user.getRole().getName();
                this.roleDescription = user.getRole().getDescription();
            }

            if (user.getStudent() != null) {
                this.linkedStudentId = user.getStudent().getId();
                this.linkedStudentCode = user.getStudent().getStudentCode();
                this.linkedStudentName = user.getStudent().getFullName();
                this.linkedProfileType = "STUDENT";
            } else if ("ROLE_LECTURER".equals(this.roleName)) {
                this.linkedProfileType = "LECTURER";
            } else if ("ROLE_ADMIN".equals(this.roleName)) {
                this.linkedProfileType = "ADMIN";
            } else {
                this.linkedProfileType = "NONE";
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleDescription() {
        return roleDescription;
    }

    public void setRoleDescription(String roleDescription) {
        this.roleDescription = roleDescription;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }

    public void setAccountLocked(boolean accountLocked) {
        this.accountLocked = accountLocked;
    }

    public Long getLinkedStudentId() {
        return linkedStudentId;
    }

    public void setLinkedStudentId(Long linkedStudentId) {
        this.linkedStudentId = linkedStudentId;
    }

    public String getLinkedStudentCode() {
        return linkedStudentCode;
    }

    public void setLinkedStudentCode(String linkedStudentCode) {
        this.linkedStudentCode = linkedStudentCode;
    }

    public String getLinkedStudentName() {
        return linkedStudentName;
    }

    public void setLinkedStudentName(String linkedStudentName) {
        this.linkedStudentName = linkedStudentName;
    }

    public String getLinkedProfileType() {
        return linkedProfileType;
    }

    public void setLinkedProfileType(String linkedProfileType) {
        this.linkedProfileType = linkedProfileType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFormattedCreatedAt() {
        return formattedCreatedAt;
    }

    public void setFormattedCreatedAt(String formattedCreatedAt) {
        this.formattedCreatedAt = formattedCreatedAt;
    }
}
