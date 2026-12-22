package com.sums.university.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submission_feedback",
    indexes = {
        @Index(name = "idx_feedback_attempt", columnList = "attempt_id")
    }
)
public class SubmissionFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private AssignmentSubmissionAttempt attempt;

    @Column(name = "lecturer_id")
    private Long lecturerId;

    @Column(name = "lecturer_name", length = 100)
    private String lecturerName;

    @Column(name = "general_feedback", length = org.hibernate.Length.LONG32)
    private String generalFeedback;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "areas_for_improvement", columnDefinition = "TEXT")
    private String areasForImprovement;

    @Column(name = "revision_instructions", columnDefinition = "TEXT")
    private String revisionInstructions;

    @Column(name = "internal_notes", columnDefinition = "TEXT")
    private String internalNotes;

    @Column(name = "is_student_visible", nullable = false)
    private boolean isStudentVisible = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public SubmissionFeedback() {
        this.createdAt = LocalDateTime.now();
    }

    public SubmissionFeedback(AssignmentSubmissionAttempt attempt, Long lecturerId, String lecturerName,
                              String generalFeedback, String strengths, String areasForImprovement,
                              String revisionInstructions, String internalNotes, boolean isStudentVisible) {
        this.attempt = attempt;
        this.lecturerId = lecturerId;
        this.lecturerName = lecturerName;
        this.generalFeedback = generalFeedback;
        this.strengths = strengths;
        this.areasForImprovement = areasForImprovement;
        this.revisionInstructions = revisionInstructions;
        this.internalNotes = internalNotes;
        this.isStudentVisible = isStudentVisible;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AssignmentSubmissionAttempt getAttempt() {
        return attempt;
    }

    public void setAttempt(AssignmentSubmissionAttempt attempt) {
        this.attempt = attempt;
    }

    public Long getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Long lecturerId) {
        this.lecturerId = lecturerId;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public String getGeneralFeedback() {
        return generalFeedback;
    }

    public void setGeneralFeedback(String generalFeedback) {
        this.generalFeedback = generalFeedback;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getAreasForImprovement() {
        return areasForImprovement;
    }

    public void setAreasForImprovement(String areasForImprovement) {
        this.areasForImprovement = areasForImprovement;
    }

    public String getRevisionInstructions() {
        return revisionInstructions;
    }

    public void setRevisionInstructions(String revisionInstructions) {
        this.revisionInstructions = revisionInstructions;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public boolean isStudentVisible() {
        return isStudentVisible;
    }

    public void setStudentVisible(boolean studentVisible) {
        isStudentVisible = studentVisible;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

