package com.sums.university.entity;

public enum AcademicStandingStatus {
    HONORS("President's Honor List / Distinction", "badge-primary"),
    DEANS_LIST("Dean's Commendation List", "badge-info"),
    GOOD_STANDING("Good Academic Standing", "badge-success"),
    ACADEMIC_WARNING("Academic Warning", "badge-warning"),
    ACADEMIC_PROBATION("Academic Probation", "badge-danger"),
    ACADEMIC_SUSPENSION("Academic Suspension Review", "badge-dark"),
    PENDING_EVALUATION("Pending Official Evaluation", "badge-secondary");

    private final String displayName;
    private final String badgeClass;

    AcademicStandingStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isGoodOrBetter() {
        return this == GOOD_STANDING || this == HONORS || this == DEANS_LIST;
    }

    public boolean isWarningOrProbation() {
        return this == ACADEMIC_WARNING || this == ACADEMIC_PROBATION || this == ACADEMIC_SUSPENSION;
    }
}

