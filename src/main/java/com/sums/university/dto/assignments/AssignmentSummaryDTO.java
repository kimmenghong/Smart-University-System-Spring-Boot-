package com.sums.university.dto.assignments;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentDeadlineState;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.AssignmentType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AssignmentSummaryDTO {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private Long id;
    private String title;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private Long classSectionId;
    private AssignmentType assignmentType;
    private AssignmentStatus status;
    private AssignmentDeadlineState deadlineState;
    private LocalDateTime dueAt;
    private int attachmentCount;
    private long submissionCount;

    public AssignmentSummaryDTO() {}

    public AssignmentSummaryDTO(Assignment a, AssignmentDeadlineState deadlineState, long submissionCount) {
        if (a != null) {
            this.id = a.getId();
            this.title = a.getTitle();
            this.assignmentType = a.getAssignmentType() != null ? a.getAssignmentType() : AssignmentType.HOMEWORK;
            this.status = a.getStatus();
            this.deadlineState = deadlineState;
            this.dueAt = a.getDueAt();
            this.attachmentCount = a.getAttachments() != null ? a.getAttachments().size() : 0;
            this.submissionCount = submissionCount;

            if (a.getClassSection() != null) {
                this.classSectionId = a.getClassSection().getId();
                this.sectionCode = a.getClassSection().getSectionCode();
                if (a.getClassSection().getCourse() != null) {
                    this.courseCode = a.getClassSection().getCourse().getCourseCode();
                    this.courseTitle = a.getClassSection().getCourse().getTitle();
                }
            }
        }
    }

    public String getFormattedDueAt() {
        return dueAt != null ? dueAt.format(FORMATTER) : "N/A";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public AssignmentType getAssignmentType() {
        return assignmentType;
    }

    public void setAssignmentType(AssignmentType assignmentType) {
        this.assignmentType = assignmentType;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public AssignmentDeadlineState getDeadlineState() {
        return deadlineState;
    }

    public void setDeadlineState(AssignmentDeadlineState deadlineState) {
        this.deadlineState = deadlineState;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public int getAttachmentCount() {
        return attachmentCount;
    }

    public void setAttachmentCount(int attachmentCount) {
        this.attachmentCount = attachmentCount;
    }

    public long getSubmissionCount() {
        return submissionCount;
    }

    public void setSubmissionCount(long submissionCount) {
        this.submissionCount = submissionCount;
    }
}

