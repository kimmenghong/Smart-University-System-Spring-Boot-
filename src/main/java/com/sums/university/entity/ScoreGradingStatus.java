package com.sums.university.entity;

public enum ScoreGradingStatus {
    NOT_GRADED("Not Graded", "badge-secondary"),
    GRADED("Graded", "badge-success"),
    EXCUSED("Excused", "badge-info"),
    MISSING("Missing", "badge-danger"),
    INCOMPLETE("Incomplete", "badge-warning");

    private final String displayName;
    private final String badgeClass;

    ScoreGradingStatus(String displayName, String badgeClass) {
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

