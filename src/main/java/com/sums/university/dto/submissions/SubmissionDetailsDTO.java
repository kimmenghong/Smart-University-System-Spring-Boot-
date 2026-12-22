package com.sums.university.dto.submissions;

import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SubmissionDetailsDTO {

    private Long id;
    private Long assignmentId;
    private String assignmentTitle;
    private String assignmentInstructions;
    private String courseCode;
    private String courseTitle;
    private String classSectionCode;
    private Long classSectionId;
    private Long studentId;
    private String studentCode;
    private String studentName;
    private Integer currentAttemptNumber;
    private SubmissionStatus status;
    private boolean isLate;
    private BigDecimal grade;
    private BigDecimal maxScore;
    private LocalDateTime firstSubmittedAt;
    private LocalDateTime lastSubmittedAt;
    private LocalDateTime returnedAt;
    private LocalDateTime dueAt;
    private LocalDateTime closingAt;
    private boolean allowLateSubmission;
    private boolean allowResubmission;
    private boolean canResubmit;
    private boolean isGradePublished;
    private List<SubmissionAttemptDTO> attempts = new ArrayList<>();
    private SubmissionAttemptDTO latestAttempt;

    public SubmissionDetailsDTO() {}

    public SubmissionDetailsDTO(AssignmentSubmission submission, boolean studentView, boolean isGradePublished) {
        if (submission != null) {
            this.id = submission.getId();
            this.studentId = submission.getStudent() != null ? submission.getStudent().getId() : null;
            this.studentCode = submission.getStudent() != null ? submission.getStudent().getStudentCode() : "";
            this.studentName = submission.getStudent() != null ? submission.getStudent().getDisplayName() : "";
            this.currentAttemptNumber = submission.getCurrentAttemptNumber();
            this.status = submission.getStatus();
            this.isLate = submission.isLate();
            this.isGradePublished = isGradePublished;
            // Student sees score only if published; lecturer/admin sees score always
            this.grade = (!studentView || isGradePublished) ? submission.getGrade() : null;
            this.firstSubmittedAt = submission.getFirstSubmittedAt();
            this.lastSubmittedAt = submission.getLastSubmittedAt();
            this.returnedAt = submission.getReturnedAt();

            if (submission.getAssignment() != null) {
                var a = submission.getAssignment();
                this.assignmentId = a.getId();
                this.assignmentTitle = a.getTitle();
                this.assignmentInstructions = a.getInstructions();
                this.maxScore = a.getMaxScore();
                this.dueAt = a.getDueAt();
                this.closingAt = a.getClosingAt();
                this.allowLateSubmission = a.isAllowLateSubmission();

                if (a.getClassSection() != null) {
                    this.classSectionId = a.getClassSection().getId();
                    this.classSectionCode = a.getClassSection().getSectionCode();
                    if (a.getClassSection().getCourse() != null) {
                        this.courseCode = a.getClassSection().getCourse().getCourseCode();
                        this.courseTitle = a.getClassSection().getCourse().getTitle();
                    }
                }
            }

            if (submission.getAttempts() != null) {
                this.attempts = submission.getAttempts().stream()
                        .map(att -> new SubmissionAttemptDTO(att, studentView))
                        .toList();
                if (!this.attempts.isEmpty()) {
                    this.latestAttempt = this.attempts.get(this.attempts.size() - 1);
                }
            }
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAssignmentInstructions() {
        return assignmentInstructions;
    }

    public void setAssignmentInstructions(String assignmentInstructions) {
        this.assignmentInstructions = assignmentInstructions;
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

    public String getClassSectionCode() {
        return classSectionCode;
    }

    public void setClassSectionCode(String classSectionCode) {
        this.classSectionCode = classSectionCode;
    }

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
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

    public LocalDateTime getFirstSubmittedAt() {
        return firstSubmittedAt;
    }

    public void setFirstSubmittedAt(LocalDateTime firstSubmittedAt) {
        this.firstSubmittedAt = firstSubmittedAt;
    }

    public LocalDateTime getLastSubmittedAt() {
        return lastSubmittedAt;
    }

    public void setLastSubmittedAt(LocalDateTime lastSubmittedAt) {
        this.lastSubmittedAt = lastSubmittedAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getClosingAt() {
        return closingAt;
    }

    public void setClosingAt(LocalDateTime closingAt) {
        this.closingAt = closingAt;
    }

    public boolean isAllowLateSubmission() {
        return allowLateSubmission;
    }

    public void setAllowLateSubmission(boolean allowLateSubmission) {
        this.allowLateSubmission = allowLateSubmission;
    }

    public boolean isAllowResubmission() {
        return allowResubmission;
    }

    public void setAllowResubmission(boolean allowResubmission) {
        this.allowResubmission = allowResubmission;
    }

    public boolean isCanResubmit() {
        return canResubmit;
    }

    public void setCanResubmit(boolean canResubmit) {
        this.canResubmit = canResubmit;
    }

    public boolean isGradePublished() {
        return isGradePublished;
    }

    public void setGradePublished(boolean gradePublished) {
        isGradePublished = gradePublished;
    }

    public List<SubmissionAttemptDTO> getAttempts() {
        return attempts;
    }

    public void setAttempts(List<SubmissionAttemptDTO> attempts) {
        this.attempts = attempts;
    }

    public SubmissionAttemptDTO getLatestAttempt() {
        return latestAttempt;
    }

    public void setLatestAttempt(SubmissionAttemptDTO latestAttempt) {
        this.latestAttempt = latestAttempt;
    }
}

