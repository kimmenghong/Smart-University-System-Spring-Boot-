package com.sums.university.dto;

public class HomeworkSummaryDTO {
    private String title;
    private String subject;
    private String dueDate;
    private String status; // "Pending", "Submitted", "Overdue", "Graded"
    private String statusBadgeClass; // "warning", "info", "danger", "success"

    public HomeworkSummaryDTO() {}

    public HomeworkSummaryDTO(String title, String subject, String dueDate, String status, String statusBadgeClass) {
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.status = status;
        this.statusBadgeClass = statusBadgeClass;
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

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusBadgeClass() {
        return statusBadgeClass;
    }

    public void setStatusBadgeClass(String statusBadgeClass) {
        this.statusBadgeClass = statusBadgeClass;
    }
}
