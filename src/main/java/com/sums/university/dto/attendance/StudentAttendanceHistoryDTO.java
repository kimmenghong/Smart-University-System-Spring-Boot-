package com.sums.university.dto.attendance;

import com.sums.university.entity.AttendanceRecord;
import com.sums.university.entity.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentAttendanceHistoryDTO {

    private Long recordId;
    private Long sessionId;
    private LocalDate sessionDate;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private String topic;
    private AttendanceStatus status;
    private String remarks;
    private String recordedBy;
    private LocalDateTime recordedAt;

    public StudentAttendanceHistoryDTO() {}

    public StudentAttendanceHistoryDTO(AttendanceRecord record) {
        this.recordId = record.getId();
        if (record.getAttendanceSession() != null) {
            this.sessionId = record.getAttendanceSession().getId();
            this.sessionDate = record.getAttendanceSession().getSessionDate();
            this.topic = record.getAttendanceSession().getTopic();
            if (record.getAttendanceSession().getClassSection() != null) {
                this.sectionCode = record.getAttendanceSession().getClassSection().getSectionCode();
                if (record.getAttendanceSession().getClassSection().getCourse() != null) {
                    this.courseCode = record.getAttendanceSession().getClassSection().getCourse().getCode();
                    this.courseTitle = record.getAttendanceSession().getClassSection().getCourse().getTitle();
                }
            }
        }
        this.status = record.getStatus();
        this.remarks = record.getRemarks();
        this.recordedBy = record.getRecordedBy();
        this.recordedAt = record.getRecordedAt();
    }

    public Long getRecordId() {
        return recordId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public String getTopic() {
        return topic;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
