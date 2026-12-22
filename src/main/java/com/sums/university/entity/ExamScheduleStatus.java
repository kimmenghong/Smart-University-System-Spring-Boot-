package com.sums.university.entity;

public enum ExamScheduleStatus {
    SCHEDULED("Scheduled", "badge bg-info-subtle text-info-emphasis border border-info-subtle"),
    IN_PROGRESS("In Progress", "badge bg-primary-subtle text-primary border border-primary-subtle"),
    COMPLETED("Completed", "badge bg-success-subtle text-success border border-success-subtle"),
    POSTPONED("Postponed", "badge bg-warning-subtle text-warning-emphasis border border-warning-subtle"),
    CANCELLED("Cancelled", "badge bg-danger-subtle text-danger border border-danger-subtle");

    private final String displayName;
    private final String badgeClass;

    ExamScheduleStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isActive() {
        return this != CANCELLED && this != COMPLETED;
    }
}

