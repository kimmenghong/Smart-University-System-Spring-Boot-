package com.sums.university.dto.assignments;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AssignmentItemDTO {

    private Long id;
    private String title;
    private String description;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private LocalDateTime dueAt;
    private BigDecimal maxScore;
    private SubmissionType submissionType;
    private AssignmentStatus status;
    private boolean isSubmitted;
    private Long submissionId;
    private BigDecimal grade;
    private String feedback;
    private boolean isOverdue;

    public AssignmentItemDTO() {}

    public AssignmentItemDTO(Assignment a, AssignmentSubmission sub, LocalDateTime now) {
        this.id = a.getId();
        this.title = a.getTitle();
        this.description = a.getDescription();
        if (a.getClassSection() != null) {
            this.sectionCode = a.getClassSection().getSectionCode();
            if (a.getClassSection().getCourse() != null) {
                this.courseCode = a.getClassSection().getCourse().getCode();
                this.courseTitle = a.getClassSection().getCourse().getTitle();
            }
        }
        this.dueAt = a.getDueAt();
        this.maxScore = a.getMaxScore();
        this.submissionType = a.getSubmissionType();
        this.status = a.getStatus();

        if (sub != null) {
            this.isSubmitted = true;
            this.submissionId = sub.getId();
            this.grade = sub.getGrade();
            this.feedback = sub.getFeedback();
        } else {
            this.isSubmitted = false;
        }

        this.isOverdue = !this.isSubmitted && a.getDueAt() != null && now != null && now.isAfter(a.getDueAt());
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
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

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public SubmissionType getSubmissionType() {
        return submissionType;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public boolean isSubmitted() {
        return isSubmitted;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public boolean isOverdue() {
        return isOverdue;
    }

    public String getDueDateDisplay() {
        return dueAt != null ? dueAt.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a")) : "No due date";
    }

    public String getSubmissionStatus() {
        if (grade != null) return "GRADED";
        if (isSubmitted) return "SUBMITTED";
        if (isOverdue) return "OVERDUE";
        return "PENDING";
    }

    public String getScoreDisplay() {
        if (grade != null && maxScore != null) {
            return grade + " / " + maxScore;
        }
        if (isSubmitted) {
            return "Submitted (Under Review)";
        }
        return "Unscored";
    }
}
