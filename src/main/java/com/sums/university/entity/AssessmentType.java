package com.sums.university.entity;

public enum AssessmentType {
    QUIZ("Quiz", "badge bg-info-subtle text-info-emphasis border border-info-subtle"),
    MIDTERM("Midterm Exam", "badge bg-primary-subtle text-primary border border-primary-subtle"),
    FINAL("Final Exam", "badge bg-danger-subtle text-danger border border-danger-subtle"),
    PRACTICAL("Practical Exam", "badge bg-success-subtle text-success border border-success-subtle"),
    PROJECT("Project Assessment", "badge bg-purple-subtle text-purple border border-purple-subtle"),
    ASSIGNMENT("Assignment", "badge bg-secondary-subtle text-secondary border border-secondary-subtle"),
    OTHER("Other Assessment", "badge bg-dark-subtle text-dark border border-dark-subtle");

    private final String displayName;
    private final String badgeClass;

    AssessmentType(String displayName, String badgeClass) {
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

