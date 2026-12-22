package com.sums.university.dto.submissions;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class SubmissionDraftForm {

    @NotNull(message = "Assignment ID is required")
    private Long assignmentId;

    private String submissionText;

    private List<MultipartFile> files = new ArrayList<>();

    public SubmissionDraftForm() {}

    public SubmissionDraftForm(Long assignmentId, String submissionText) {
        this.assignmentId = assignmentId;
        this.submissionText = submissionText;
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
}

