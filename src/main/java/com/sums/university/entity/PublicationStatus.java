package com.sums.university.entity;

public enum PublicationStatus {
    DRAFT("Draft", "badge-secondary", true),
    SUBMITTED("Submitted for Review", "badge-info", false),
    UNDER_REVIEW("Under Review", "badge-warning", false),
    APPROVED("Approved", "badge-primary", false),
    REJECTED("Rejected / Returned", "badge-danger", true),
    PUBLISHED("Published Officially", "badge-success", false),
    SUPERSEDED("Superseded / Revised", "badge-dark", false),
    ARCHIVED("Archived", "badge-light", false);

    private final String displayName;
    private final String badgeClass;
    private final boolean editable;

    PublicationStatus(String displayName, String badgeClass, boolean editable) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.editable = editable;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isEditable() {
        return editable;
    }

    public boolean isPublished() {
        return this == PUBLISHED;
    }

    public boolean isApproved() {
        return this == APPROVED;
    }

    public boolean isSubmittedOrUnderReview() {
        return this == SUBMITTED || this == UNDER_REVIEW;
    }
}
