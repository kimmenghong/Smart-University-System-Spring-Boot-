package com.sums.university.dto;

public class ExamScheduleDTO {
    private String subject;
    private String examType; // "Midterm", "Final", "Quiz"
    private String date;
    private String time;
    private String room;
    private int daysRemaining;

    public ExamScheduleDTO() {}

    public ExamScheduleDTO(String subject, String examType, String date, String time, String room, int daysRemaining) {
        this.subject = subject;
        this.examType = examType;
        this.date = date;
        this.time = time;
        this.room = room;
        this.daysRemaining = daysRemaining;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public int getDaysRemaining() {
        return daysRemaining;
    }

    public void setDaysRemaining(int daysRemaining) {
        this.daysRemaining = daysRemaining;
    }
}
