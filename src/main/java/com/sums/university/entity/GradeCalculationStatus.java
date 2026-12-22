package com.sums.university.entity;

public enum GradeCalculationStatus {
    INCOMPLETE("Incomplete Components", "badge-warning"),
    CALCULATED("Calculated", "badge-success"),
    POLICY_VIOLATION("Policy Violation", "badge-danger"),
    EXEMPT("Exempt", "badge-info");

    private final String displayName;
    private final String badgeClass;

    GradeCalculationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isComplete() {
        return this == CALCULATED || this == EXEMPT;
    }
}

