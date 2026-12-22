package com.sums.university.entity;

public enum AssignmentDeadlineState {
    NOT_OPEN("Not Yet Open", "badge bg-secondary-subtle text-secondary border border-secondary-subtle", "bi-clock"),
    OPEN("Open for Submission", "badge bg-success-subtle text-success border border-success-subtle", "bi-unlock"),
    DUE_SOON("Due Soon", "badge bg-warning-subtle text-warning-emphasis border border-warning-subtle", "bi-exclamation-triangle"),
    OVERDUE("Overdue", "badge bg-danger-subtle text-danger border border-danger-subtle", "bi-alarm"),
    CLOSED("Closed", "badge bg-dark-subtle text-muted border border-secondary-subtle", "bi-lock");

    private final String displayName;
    private final String badgeClass;
    private final String iconClass;

    AssignmentDeadlineState(String displayName, String badgeClass, String iconClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.iconClass = iconClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public String getIconClass() {
        return iconClass;
    }
}

