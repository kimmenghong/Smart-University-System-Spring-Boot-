package com.sums.university.dto.dashboard;

public class ExamDTO {
    private String title;
    private String course;
    private String date;
    private String time;
    private String room;
    private String examType;
    private int daysRemaining;
    private boolean demo;

    public ExamDTO() {}

    public ExamDTO(String title, String course, String date, String time, String room,
                   String examType, int daysRemaining, boolean demo) {
        this.title = title;
        this.course = course;
        this.date = date;
        this.time = time;
        this.room = room;
        this.examType = examType;
        this.daysRemaining = daysRemaining;
        this.demo = demo;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }

    public int getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(int daysRemaining) { this.daysRemaining = daysRemaining; }

    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
}
