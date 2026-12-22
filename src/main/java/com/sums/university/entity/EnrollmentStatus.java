package com.sums.university.entity;

public enum EnrollmentStatus {
    ENROLLED("Enrolled", "badge-primary"),
    DROPPED("Dropped", "badge-secondary"),
    COMPLETED("Completed", "badge-success"),
    WITHDRAWN("Withdrawn", "badge-warning"),
    TRANSFERRED("Transferred", "badge-info");

    private final String displayName;
    private final String badgeClass;

    EnrollmentStatus() {
        this.displayName = name();
        this.badgeClass = "badge-secondary";
    }

    EnrollmentStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isWithdrawn() {
        return this == WITHDRAWN;
    }

    public boolean isTransferred() {
        return this == TRANSFERRED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
