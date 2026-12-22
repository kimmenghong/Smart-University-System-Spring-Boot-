package com.sums.university.dto.assignments;

import com.sums.university.entity.AssignmentStatus;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class AssignmentPublishForm {

    @NotNull(message = "Assignment ID is required")
    private Long assignmentId;

    @NotNull(message = "Target status is required")
    private AssignmentStatus status = AssignmentStatus.PUBLISHED;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime scheduledPublishAt;

    private Boolean notifyStudents = true;

    public AssignmentPublishForm() {}

    public AssignmentPublishForm(Long assignmentId, AssignmentStatus status) {
        this.assignmentId = assignmentId;
        this.status = status;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public LocalDateTime getScheduledPublishAt() {
        return scheduledPublishAt;
    }

    public void setScheduledPublishAt(LocalDateTime scheduledPublishAt) {
        this.scheduledPublishAt = scheduledPublishAt;
    }

    public Boolean getNotifyStudents() {
        return notifyStudents;
    }

    public void setNotifyStudents(Boolean notifyStudents) {
        this.notifyStudents = notifyStudents;
    }
}

