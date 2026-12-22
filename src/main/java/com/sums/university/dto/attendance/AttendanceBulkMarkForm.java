package com.sums.university.dto.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class AttendanceBulkMarkForm {

    @NotNull(message = "Session ID is required")
    private Long sessionId;

    private String topic;

    private String action; // "save_draft" or "finalize"

    @Valid
    private List<AttendanceRecordForm> records = new ArrayList<>();

    public AttendanceBulkMarkForm() {}

    public AttendanceBulkMarkForm(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public List<AttendanceRecordForm> getRecords() {
        return records;
    }

    public void setRecords(List<AttendanceRecordForm> records) {
        this.records = records;
    }
}
