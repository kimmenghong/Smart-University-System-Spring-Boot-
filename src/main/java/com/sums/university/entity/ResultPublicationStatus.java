package com.sums.university.entity;

public enum ResultPublicationStatus {
    UNPUBLISHED("Unpublished", "badge bg-warning-subtle text-warning-emphasis border border-warning-subtle"),
    PUBLISHED("Published", "badge bg-success-subtle text-success border border-success-subtle");

    private final String displayName;
    private final String badgeClass;

    ResultPublicationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isPublished() {
        return this == PUBLISHED;
    }
}
