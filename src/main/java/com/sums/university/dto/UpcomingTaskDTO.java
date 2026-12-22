package com.sums.university.dto;

public class UpcomingTaskDTO {
    private String id;
    private String title;
    private String subject;
    private String deadline;
    private boolean completed;
    private String priority; // "High", "Medium", "Normal"

    public UpcomingTaskDTO() {}

    public UpcomingTaskDTO(String id, String title, String subject, String deadline, boolean completed, String priority) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.deadline = deadline;
        this.completed = completed;
        this.priority = priority;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
