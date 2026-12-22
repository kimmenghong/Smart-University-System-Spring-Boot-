package com.sums.university.entity;

public enum SubmissionType {
    ONLINE_TEXT("Online Text", "badge bg-info-subtle text-info border border-info-subtle"),
    FILE_UPLOAD("File Upload", "badge bg-primary-subtle text-primary border border-primary-subtle"),
    BOTH("Text & File Upload", "badge bg-success-subtle text-success border border-success-subtle"),
    EXTERNAL("External Tool / Link", "badge bg-warning-subtle text-warning-emphasis border border-warning-subtle"),
    NO_SUBMISSION("No Submission Required", "badge bg-secondary-subtle text-secondary border border-secondary-subtle");

    private final String displayName;
    private final String badgeClass;

    SubmissionType(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
