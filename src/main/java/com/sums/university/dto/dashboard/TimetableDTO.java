package com.sums.university.dto.dashboard;

public class TimetableDTO {
    private String subject;
    private String code;
    private String lecturer;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private String room;
    private String status; // "Completed", "Ongoing", "Upcoming"
    private String statusClass;
    private boolean today;

    public TimetableDTO() {}

    public TimetableDTO(String subject, String code, String lecturer, String dayOfWeek,
                        String startTime, String endTime, String room, String status,
                        String statusClass, boolean today) {
        this.subject = subject;
        this.code = code;
        this.lecturer = lecturer;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.status = status;
        this.statusClass = statusClass;
        this.today = today;
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLecturer() { return lecturer; }
    public void setLecturer(String lecturer) { this.lecturer = lecturer; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStatusClass() { return statusClass; }
    public void setStatusClass(String statusClass) { this.statusClass = statusClass; }

    public boolean isToday() { return today; }
    public void setToday(boolean today) { this.today = today; }
}
