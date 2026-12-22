package com.sums.university.entity;

public enum AssignmentType {
    HOMEWORK("Homework", "badge bg-primary-subtle text-primary border border-primary-subtle", "bi-journal-text"),
    COURSEWORK("Coursework", "badge bg-info-subtle text-info border border-info-subtle", "bi-book"),
    READING("Reading", "badge bg-secondary-subtle text-secondary border border-secondary-subtle", "bi-book-half"),
    PROJECT("Project", "badge bg-purple-subtle text-purple border border-purple-subtle", "bi-kanban"),
    PRACTICAL("Practical", "badge bg-success-subtle text-success border border-success-subtle", "bi-laptop"),
    LAB_WORK("Lab Work", "badge bg-warning-subtle text-warning-emphasis border border-warning-subtle", "bi-cpu"),
    RESEARCH("Research", "badge bg-dark-subtle text-dark border border-dark-subtle", "bi-search"),
    PRESENTATION("Presentation", "badge bg-danger-subtle text-danger border border-danger-subtle", "bi-easel"),
    OTHER("Other", "badge bg-light text-muted border", "bi-file-earmark-text");

    private final String displayName;
    private final String badgeClass;
    private final String iconClass;

    AssignmentType(String displayName, String badgeClass, String iconClass) {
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

