package com.sums.university.entity;

public enum AssessmentStatus {
    DRAFT("Draft", "badge bg-secondary-subtle text-secondary border border-secondary-subtle"),
    SCHEDULED("Scheduled", "badge bg-info-subtle text-info-emphasis border border-info-subtle"),
    ACTIVE("Active / In Progress", "badge bg-primary-subtle text-primary border border-primary-subtle"),
    COMPLETED("Completed", "badge bg-success-subtle text-success border border-success-subtle"),
    CANCELLED("Cancelled", "badge bg-danger-subtle text-danger border border-danger-subtle"),
    ARCHIVED("Archived", "badge bg-dark-subtle text-dark border border-dark-subtle");

    private final String displayName;
    private final String badgeClass;

    AssessmentStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isEditable() {
        return this == DRAFT || this == SCHEDULED;
    }
}
