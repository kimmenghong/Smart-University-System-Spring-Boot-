package com.sums.university.dto.auth;

public class AccountActivationResultDTO {

    public enum Status {
        SUCCESS,
        EXPIRED,
        INVALID,
        ALREADY_USED,
        PENDING_APPROVAL
    }

    private final Status status;
    private final String message;
    private final String username;
    private final String email;

    public AccountActivationResultDTO(Status status, String message, String username, String email) {
        this.status = status;
        this.message = message;
        this.username = username;
        this.email = email;
    }

    public static AccountActivationResultDTO success(String username, String email) {
        return new AccountActivationResultDTO(
                Status.SUCCESS,
                "Your account has been successfully verified and activated! You can now sign in.",
                username,
                email
        );
    }

    public static AccountActivationResultDTO expired() {
        return new AccountActivationResultDTO(
                Status.EXPIRED,
                "This activation link has expired. Please request a new verification email.",
                null,
                null
        );
    }

    public static AccountActivationResultDTO alreadyUsed() {
        return new AccountActivationResultDTO(
                Status.ALREADY_USED,
                "This activation link has already been used. Please sign in to your account.",
                null,
                null
        );
    }

    public static AccountActivationResultDTO invalid() {
        return new AccountActivationResultDTO(
                Status.INVALID,
                "The activation link is invalid or unrecognized.",
                null,
                null
        );
    }

    public boolean isSuccessful() {
        return status == Status.SUCCESS;
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }
}
