package com.sums.university.dto.timetable;

public class ScheduleConflictDTO {

    private String conflictType;
    private String conflictingResource;
    private Long conflictingScheduleId;
    private String message;

    public ScheduleConflictDTO() {}

    public ScheduleConflictDTO(String conflictType, String conflictingResource, Long conflictingScheduleId, String message) {
        this.conflictType = conflictType;
        this.conflictingResource = conflictingResource;
        this.conflictingScheduleId = conflictingScheduleId;
        this.message = message;
    }

    public String getConflictType() {
        return conflictType;
    }

    public void setConflictType(String conflictType) {
        this.conflictType = conflictType;
    }

    public String getConflictingResource() {
        return conflictingResource;
    }

    public void setConflictingResource(String conflictingResource) {
        this.conflictingResource = conflictingResource;
    }

    public Long getConflictingScheduleId() {
        return conflictingScheduleId;
    }

    public void setConflictingScheduleId(Long conflictingScheduleId) {
        this.conflictingScheduleId = conflictingScheduleId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
