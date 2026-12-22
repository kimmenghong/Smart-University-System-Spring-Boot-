package com.sums.university.dto.attendance;

import com.sums.university.entity.AttendanceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AttendanceCorrectionForm {

    @NotNull(message = "Attendance record ID is required")
    private Long recordId;

    @NotNull(message = "New attendance status is required")
    private AttendanceStatus newStatus;

    @NotBlank(message = "Correction reason is mandatory for finalized attendance")
    @Size(min = 5, max = 500, message = "Reason must be between 5 and 500 characters")
    private String correctionReason;

    public AttendanceCorrectionForm() {}

    public AttendanceCorrectionForm(Long recordId, AttendanceStatus newStatus, String correctionReason) {
        this.recordId = recordId;
        this.newStatus = newStatus;
        this.correctionReason = correctionReason;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public AttendanceStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(AttendanceStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getCorrectionReason() {
        return correctionReason;
    }

    public void setCorrectionReason(String correctionReason) {
        this.correctionReason = correctionReason;
    }
}
