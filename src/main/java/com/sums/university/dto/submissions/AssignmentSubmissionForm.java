package com.sums.university.dto.submissions;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class AssignmentSubmissionForm {

    @NotNull(message = "Assignment ID is required")
    private Long assignmentId;

    private String submissionText;

    private List<MultipartFile> files = new ArrayList<>();

    private boolean draft = false;

    private boolean confirmSubmission = false;

    public AssignmentSubmissionForm() {}

    public AssignmentSubmissionForm(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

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

    public List<MultipartFile> getFiles() {
        return files;
    }

    public void setFiles(List<MultipartFile> files) {
        this.files = files;
    }

    public boolean isDraft() {
        return draft;
    }

    public void setDraft(boolean draft) {
        this.draft = draft;
    }

    public boolean isConfirmSubmission() {
        return confirmSubmission;
    }

    public void setConfirmSubmission(boolean confirmSubmission) {
        this.confirmSubmission = confirmSubmission;
    }
}

