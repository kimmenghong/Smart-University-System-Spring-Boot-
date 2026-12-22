package com.sums.university.dto.dashboard;

public class HomeworkDTO {
    private String title;
    private String subject;
    private String dueDate;
    private String status; // "Pending", "Submitted", "Overdue", "Graded"
    private String statusBadgeClass;
    private String score;
    private String feedback;
    private boolean demo;

    public HomeworkDTO() {}

    public HomeworkDTO(String title, String subject, String dueDate, String status,
                       String statusBadgeClass, String score, String feedback, boolean demo) {
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.status = status;
        this.statusBadgeClass = statusBadgeClass;
        this.score = score;
        this.feedback = feedback;
        this.demo = demo;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStatusBadgeClass() { return statusBadgeClass; }
    public void setStatusBadgeClass(String statusBadgeClass) { this.statusBadgeClass = statusBadgeClass; }

    public String getScore() { return score; }
    public void setScore(String score) { this.score = score; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
}
