package com.sums.university.entity;

public enum SubmissionAttemptStatus {
    DRAFT("Draft", "bg-secondary"),
    SUBMITTED("Submitted", "bg-primary"),
    LATE_SUBMITTED("Late Submitted", "bg-warning text-dark"),
    UNDER_REVIEW("Under Review", "bg-info text-dark"),
    RETURNED_FOR_REVISION("Returned for Revision", "bg-danger"),
    GRADED("Graded", "bg-success"),
    CANCELLED("Cancelled", "bg-secondary");

    private final String displayName;
    private final String badgeClass;

    SubmissionAttemptStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isSubmitted() {
        return this == SUBMITTED || this == LATE_SUBMITTED || this == UNDER_REVIEW || this == GRADED;
    }

    public boolean isDraft() {
        return this == DRAFT;
    }
}

