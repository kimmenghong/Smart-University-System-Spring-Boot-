package com.sums.university.entity;

public enum SubmissionStatus {
    NOT_SUBMITTED("Not Submitted", "bg-light text-muted"),
    DRAFT("Draft", "bg-secondary"),
    SUBMITTED("Submitted", "bg-primary"),
    LATE("Late", "bg-warning text-dark"),
    LATE_SUBMITTED("Late Submitted", "bg-warning text-dark"),
    UNDER_REVIEW("Under Review", "bg-info text-dark"),
    RETURNED("Returned", "bg-danger"),
    RETURNED_FOR_REVISION("Returned for Revision", "bg-danger"),
    GRADED("Graded", "bg-success"),
    CANCELLED("Cancelled", "bg-secondary");

    private final String displayName;
    private final String badgeClass;

    SubmissionStatus(String displayName, String badgeClass) {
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
        return this == SUBMITTED || this == LATE || this == LATE_SUBMITTED || this == UNDER_REVIEW || this == GRADED;
    }

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isGraded() {
        return this == GRADED;
    }

    public boolean isReturned() {
        return this == RETURNED || this == RETURNED_FOR_REVISION;
    }
}
