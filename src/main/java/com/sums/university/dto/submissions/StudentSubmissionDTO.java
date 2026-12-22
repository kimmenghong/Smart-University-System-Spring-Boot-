package com.sums.university.dto.submissions;

import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StudentSubmissionDTO {

    private Long submissionId;
    private Long assignmentId;
    private String assignmentTitle;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private String assignmentType;
    private LocalDateTime dueAt;
    private LocalDateTime submittedAt;
    private Integer currentAttemptNumber;
    private SubmissionStatus status;
    private boolean isLate;
    private BigDecimal grade;
    private BigDecimal maxScore;
    private boolean isGradePublished;
    private boolean hasFeedback;

    public StudentSubmissionDTO() {}

    public StudentSubmissionDTO(AssignmentSubmission sub, boolean isGradePublished) {
        if (sub != null) {
            this.submissionId = sub.getId();
            this.currentAttemptNumber = sub.getCurrentAttemptNumber();
            this.status = sub.getStatus();
            this.isLate = sub.isLate();
            this.submittedAt = sub.getLastSubmittedAt() != null ? sub.getLastSubmittedAt() : sub.getSubmittedAt();
            this.isGradePublished = isGradePublished;
            this.grade = isGradePublished ? sub.getGrade() : null;
            this.hasFeedback = (sub.getFeedback() != null && !sub.getFeedback().isBlank());

            if (sub.getAssignment() != null) {
                var a = sub.getAssignment();
                this.assignmentId = a.getId();
                this.assignmentTitle = a.getTitle();
                this.assignmentType = a.getAssignmentType() != null ? a.getAssignmentType().getDisplayName() : "Assignment";
                this.dueAt = a.getDueAt();
                this.maxScore = a.getMaxScore();

                if (a.getClassSection() != null) {
                    this.sectionCode = a.getClassSection().getSectionCode();
                    if (a.getClassSection().getCourse() != null) {
                        this.courseCode = a.getClassSection().getCourse().getCourseCode();
                        this.courseTitle = a.getClassSection().getCourse().getTitle();
                    }
                }
            }
        }
    }

    // Getters and Setters

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getAssignmentType() {
        return assignmentType;
    }

    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Integer getCurrentAttemptNumber() {
        return currentAttemptNumber;
    }

    public void setCurrentAttemptNumber(Integer currentAttemptNumber) {
        this.currentAttemptNumber = currentAttemptNumber;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public boolean isLate() {
        return isLate;
    }

    public void setLate(boolean late) {
        isLate = late;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public void setGrade(BigDecimal grade) {
        this.grade = grade;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public boolean isGradePublished() {
        return isGradePublished;
    }

    public void setGradePublished(boolean gradePublished) {
        isGradePublished = gradePublished;
    }

    public boolean isHasFeedback() {
        return hasFeedback;
    }

    public void setHasFeedback(boolean hasFeedback) {
        this.hasFeedback = hasFeedback;
    }
}

