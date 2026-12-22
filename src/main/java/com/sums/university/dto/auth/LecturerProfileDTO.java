package com.sums.university.dto.auth;

import com.sums.university.entity.User;

/**
 * Data Transfer Object representing a verified Lecturer / Faculty Profile.
 */
public class LecturerProfileDTO {

    private final Long id;
    private final String username;
    private final String email;
    private final String displayName;
    private final String roleName;
    private final boolean enabled;

    public LecturerProfileDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.displayName = user.getDisplayName();
        this.roleName = user.getRole() != null ? user.getRole().getName() : "ROLE_LECTURER";
        this.enabled = user.isEnabled();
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

    public boolean isEnabled() {
        return enabled;
    }
}
