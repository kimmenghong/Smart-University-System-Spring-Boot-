package com.sums.university.entity;

public enum ExaminationMode {
    IN_PERSON("In-Person (On Campus)", "badge bg-primary-subtle text-primary border border-primary-subtle"),
    ONLINE("Online / Virtual", "badge bg-info-subtle text-info-emphasis border border-info-subtle"),
    HYBRID("Hybrid (Campus & Virtual)", "badge bg-purple-subtle text-purple border border-purple-subtle");

    private final String displayName;
    private final String badgeClass;

    ExaminationMode(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean requiresPhysicalClassroom() {
        return this == IN_PERSON || this == HYBRID;
    }
}
