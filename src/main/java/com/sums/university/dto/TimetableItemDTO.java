package com.sums.university.dto;

public class TimetableItemDTO {
    private String subject;
    private String code;
    private String lecturer;
    private String startTime;
    private String endTime;
    private String room;
    private String status; // "Completed", "Ongoing", "Upcoming"
    private String statusClass; // "success", "primary", "secondary"

    public TimetableItemDTO() {}

    public TimetableItemDTO(String subject, String code, String lecturer, String startTime,
                            String endTime, String room, String status, String statusClass) {
        this.subject = subject;
        this.code = code;
        this.lecturer = lecturer;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.status = status;
        this.statusClass = statusClass;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLecturer() {
        return lecturer;
    }

    public void setLecturer(String lecturer) {
        this.lecturer = lecturer;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusClass() {
        return statusClass;
    }

    public void setStatusClass(String statusClass) {
        this.statusClass = statusClass;
    }
}
