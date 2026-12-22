package com.sums.university.entity;

public enum RepeatCoursePolicy {
    ALL_ATTEMPTS_COUNT("All Attempts Count", "Every course attempt is included in GPA calculation"),
    LATEST_ATTEMPT_COUNTS("Latest Attempt Counts", "Only the most recent course attempt is counted toward GPA"),
    HIGHEST_ATTEMPT_COUNTS("Highest Attempt Counts", "Only the attempt with the highest grade point is counted toward GPA"),
    FIRST_ATTEMPT_COUNTS("First Attempt Counts", "Only the original first attempt is counted toward GPA");

    private final String displayName;
    private final String description;

    RepeatCoursePolicy(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}

