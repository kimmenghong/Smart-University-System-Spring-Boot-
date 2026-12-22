package com.sums.university.dto.attendance;

import com.sums.university.entity.AttendanceStatus;

public class SessionRosterItemDTO {

    private Long studentId;
    private String studentCode;
    private String fullName;
    private String email;
    private AttendanceStatus status;
    private String remarks;

    public SessionRosterItemDTO() {}

    public SessionRosterItemDTO(Long studentId, String studentCode, String fullName, String email,
                                AttendanceStatus status, String remarks) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.email = email;
        this.status = status != null ? status : AttendanceStatus.PRESENT;
        this.remarks = remarks;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
