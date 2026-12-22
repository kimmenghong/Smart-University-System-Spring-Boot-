package com.sums.university.dto.examination;

import java.time.LocalDate;
import java.time.LocalTime;

public class ExaminationConflictDTO {

    public enum ConflictType {
        CLASSROOM("Classroom Conflict"),
        LECTURER("Lecturer Conflict"),
        SECTION("Section Overlap Conflict"),
        STUDENT("Student Examination Conflict");

        private final String label;

        ConflictType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private ConflictType conflictType;
    private String conflictMessage;
    private String resourceName;
    private Long conflictingScheduleId;
    private String conflictingExamTitle;
    private String conflictingCourseName;
    private LocalDate conflictingDate;
    private LocalTime conflictingStartTime;
    private LocalTime conflictingEndTime;

    public ExaminationConflictDTO() {}

    public ExaminationConflictDTO(ConflictType conflictType, String conflictMessage, String resourceName,
                                  Long conflictingScheduleId, String conflictingExamTitle,
                                  String conflictingCourseName, LocalDate conflictingDate,
                                  LocalTime conflictingStartTime, LocalTime conflictingEndTime) {
        this.conflictType = conflictType;
        this.conflictMessage = conflictMessage;
        this.resourceName = resourceName;
        this.conflictingScheduleId = conflictingScheduleId;
        this.conflictingExamTitle = conflictingExamTitle;
        this.conflictingCourseName = conflictingCourseName;
        this.conflictingDate = conflictingDate;
        this.conflictingStartTime = conflictingStartTime;
        this.conflictingEndTime = conflictingEndTime;
    }

    public ConflictType getConflictType() {
        return conflictType;
    }

    public void setConflictType(ConflictType conflictType) {
        this.conflictType = conflictType;
    }

    public String getConflictMessage() {
        return conflictMessage;
    }

    public void setConflictMessage(String conflictMessage) {
        this.conflictMessage = conflictMessage;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public Long getConflictingScheduleId() {
        return conflictingScheduleId;
    }

    public void setConflictingScheduleId(Long conflictingScheduleId) {
        this.conflictingScheduleId = conflictingScheduleId;
    }

    public String getConflictingExamTitle() {
        return conflictingExamTitle;
    }

    public void setConflictingExamTitle(String conflictingExamTitle) {
        this.conflictingExamTitle = conflictingExamTitle;
    }

    public String getConflictingCourseName() {
        return conflictingCourseName;
    }

    public void setConflictingCourseName(String conflictingCourseName) {
        this.conflictingCourseName = conflictingCourseName;
    }

    public LocalDate getConflictingDate() {
        return conflictingDate;
    }

    public void setConflictingDate(LocalDate conflictingDate) {
        this.conflictingDate = conflictingDate;
    }

    public LocalTime getConflictingStartTime() {
        return conflictingStartTime;
    }

    public void setConflictingStartTime(LocalTime conflictingStartTime) {
        this.conflictingStartTime = conflictingStartTime;
    }

    public LocalTime getConflictingEndTime() {
        return conflictingEndTime;
    }

    public void setConflictingEndTime(LocalTime conflictingEndTime) {
        this.conflictingEndTime = conflictingEndTime;
    }

    public String getConflictingTimeRange() {
        return (conflictingStartTime != null ? conflictingStartTime.toString() : "") + " - " +
                (conflictingEndTime != null ? conflictingEndTime.toString() : "");
    }
}
