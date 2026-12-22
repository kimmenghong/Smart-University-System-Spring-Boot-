package com.sums.university.dto.assignments;

import org.springframework.web.multipart.MultipartFile;

public class SubmissionForm {

    private Long assignmentId;
    private String submissionText;
    private MultipartFile file;

    public SubmissionForm() {}

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public void setSubmissionText(String submissionText) {
        this.submissionText = submissionText;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}
