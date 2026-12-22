package com.sums.university.dto.auth;

import jakarta.validation.constraints.NotBlank;

public class PasswordResetRequestForm {

    @NotBlank(message = "Please enter your username or registered email address")
    private String identifier;

    public PasswordResetRequestForm() {}

    public PasswordResetRequestForm(String identifier) {
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}
