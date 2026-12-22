package com.sums.university.entity;

public enum AssignmentStatus {
    DRAFT("Draft", "badge bg-secondary-subtle text-secondary border border-secondary-subtle"),
    SCHEDULED("Scheduled", "badge bg-info-subtle text-info border border-info-subtle"),
    PUBLISHED("Published", "badge bg-success-subtle text-success border border-success-subtle"),
    CLOSED("Closed", "badge bg-warning-subtle text-warning-emphasis border border-warning-subtle"),
    ARCHIVED("Archived", "badge bg-dark-subtle text-muted border border-secondary-subtle"),
    CANCELLED("Cancelled", "badge bg-danger-subtle text-danger border border-danger-subtle");

    private final String displayName;
    private final String badgeClass;

    AssignmentStatus(String displayName, String badgeClass) {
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

    public boolean isStudentVisible() {
        return this == PUBLISHED || this == CLOSED;
    }
}
