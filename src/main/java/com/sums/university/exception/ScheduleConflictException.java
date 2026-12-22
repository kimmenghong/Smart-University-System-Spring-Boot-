package com.sums.university.exception;

public class ScheduleConflictException extends IllegalStateException {

    private final String conflictType;
    private final String conflictingResource;
    private final Long conflictingScheduleId;

    public ScheduleConflictException(String conflictType, String conflictingResource, Long conflictingScheduleId, String message) {
        super(message);
        this.conflictType = conflictType;
        this.conflictingResource = conflictingResource;
        this.conflictingScheduleId = conflictingScheduleId;
    }

    public ScheduleConflictException(String message) {
        super(message);
        this.conflictType = "SCHEDULE_CONFLICT";
        this.conflictingResource = null;
        this.conflictingScheduleId = null;
    }

    public String getConflictType() {
        return conflictType;
    }

    public String getConflictingResource() {
        return conflictingResource;
    }

    public Long getConflictingScheduleId() {
        return conflictingScheduleId;
    }
}
