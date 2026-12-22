package com.sums.university.entity;

public enum SessionStatus {
    DRAFT("Draft"),
    OPEN("Open for Marking"),
    FINALIZED("Finalized"),
    CANCELLED("Cancelled"),
    // Backward compatibility aliases
    SCHEDULED("Draft"),
    COMPLETED("Finalized");

    private final String displayName;

    SessionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isFinalized() {
        return this == FINALIZED || this == COMPLETED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean canRecordAttendance() {
        return this != FINALIZED && this != COMPLETED && this != CANCELLED;
    }
}

