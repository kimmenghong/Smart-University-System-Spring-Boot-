package com.sums.university.entity;

public enum AssignmentSubmissionType {
    ONLINE_TEXT("Online Text"),
    FILE_UPLOAD("File Upload"),
    BOTH("Text & File Upload"),
    EXTERNAL("External Tool / Link"),
    NO_SUBMISSION("No Submission Required");

    private final String displayName;

    AssignmentSubmissionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

