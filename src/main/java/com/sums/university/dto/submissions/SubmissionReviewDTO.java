package com.sums.university.dto.submissions;

import java.util.List;

public class SubmissionReviewDTO {

    private SubmissionDetailsDTO submission;
    private SubmissionAttemptDTO selectedAttempt;
    private List<SubmissionAttemptDTO> allAttempts;
    private SubmissionFeedbackForm feedbackForm;
    private SubmissionGradeForm gradeForm;
    private SubmissionRevisionForm revisionForm;
    private Long assessmentId;
    private String assessmentTitle;

    public SubmissionReviewDTO() {}

    public SubmissionReviewDTO(SubmissionDetailsDTO submission, SubmissionAttemptDTO selectedAttempt,
                               List<SubmissionAttemptDTO> allAttempts, Long assessmentId, String assessmentTitle) {
        this.submission = submission;
        this.selectedAttempt = selectedAttempt;
        this.allAttempts = allAttempts;
        this.assessmentId = assessmentId;
        this.assessmentTitle = assessmentTitle;

        if (submission != null && selectedAttempt != null) {
            this.feedbackForm = new SubmissionFeedbackForm(selectedAttempt.getId());
            this.gradeForm = new SubmissionGradeForm(submission.getId(), selectedAttempt.getId());
            this.gradeForm.setScore(selectedAttempt.getScore() != null ? selectedAttempt.getScore() : submission.getGrade());
            this.revisionForm = new SubmissionRevisionForm(submission.getId(), selectedAttempt.getId());
        }
    }

    public SubmissionDetailsDTO getSubmission() {
        return submission;
    }

    public void setSubmission(SubmissionDetailsDTO submission) {
        this.submission = submission;
    }

    public SubmissionAttemptDTO getSelectedAttempt() {
        return selectedAttempt;
    }

    public void setSelectedAttempt(SubmissionAttemptDTO selectedAttempt) {
        this.selectedAttempt = selectedAttempt;
    }

    public List<SubmissionAttemptDTO> getAllAttempts() {
        return allAttempts;
    }

    public void setAllAttempts(List<SubmissionAttemptDTO> allAttempts) {
        this.allAttempts = allAttempts;
    }

    public SubmissionFeedbackForm getFeedbackForm() {
        return feedbackForm;
    }

    public void setFeedbackForm(SubmissionFeedbackForm feedbackForm) {
        this.feedbackForm = feedbackForm;
    }

    public SubmissionGradeForm getGradeForm() {
        return gradeForm;
    }

    public void setGradeForm(SubmissionGradeForm gradeForm) {
        this.gradeForm = gradeForm;
    }

    public SubmissionRevisionForm getRevisionForm() {
        return revisionForm;
    }

    public void setRevisionForm(SubmissionRevisionForm revisionForm) {
        this.revisionForm = revisionForm;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getAssessmentTitle() {
        return assessmentTitle;
    }

    public void setAssessmentTitle(String assessmentTitle) {
        this.assessmentTitle = assessmentTitle;
    }
}

