package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "assignment_submissions",
    indexes = {
        @Index(name = "idx_submissions_assignment", columnList = "assignment_id"),
        @Index(name = "idx_submissions_student", columnList = "student_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_submission_assignment_student", columnNames = {"assignment_id", "student_id"})
    }
)
public class AssignmentSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "current_attempt_number", nullable = false)
    private Integer currentAttemptNumber = 1;

    @Column(name = "submission_text", columnDefinition = "TEXT")
    private String submissionText;

    @Column(name = "file_path", length = 255)
    private String filePath;

    @Column(name = "original_file_name", length = 200)
    private String originalFileName;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SubmissionStatus status = SubmissionStatus.SUBMITTED;

    @Column(precision = 6, scale = 2)
    private BigDecimal grade;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "graded_by", length = 50)
    private String gradedBy;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @Column(name = "is_late", nullable = false)
    private boolean isLate = false;

    @Column(name = "first_submitted_at")
    private LocalDateTime firstSubmittedAt;

    @Column(name = "last_submitted_at")
    private LocalDateTime lastSubmittedAt;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("attemptNumber ASC")
    private List<AssignmentSubmissionAttempt> attempts = new ArrayList<>();

    public AssignmentSubmission() {
        this.submittedAt = LocalDateTime.now();
    }

    public AssignmentSubmission(Assignment assignment, Student student, String submissionText,
                                String filePath, String originalFileName, Long fileSizeBytes,
                                String contentType, SubmissionStatus status) {
        this.assignment = assignment;
        this.student = student;
        this.submissionText = submissionText;
        this.filePath = filePath;
        this.originalFileName = originalFileName;
        this.fileSizeBytes = fileSizeBytes;
        this.contentType = contentType;
        this.status = status != null ? status : SubmissionStatus.SUBMITTED;
        this.submittedAt = LocalDateTime.now();
        this.firstSubmittedAt = LocalDateTime.now();
        this.lastSubmittedAt = LocalDateTime.now();
        this.currentAttemptNumber = 1;
    }

    @PrePersist
    protected void onCreate() {
        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
        if (currentAttemptNumber == null) {
            currentAttemptNumber = 1;
        }
    }

    public void addAttempt(AssignmentSubmissionAttempt attempt) {
        attempts.add(attempt);
        attempt.setSubmission(this);
    }

    public AssignmentSubmissionAttempt getLatestAttempt() {
        if (attempts == null || attempts.isEmpty()) {
            return null;
        }
        return attempts.get(attempts.size() - 1);
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Integer getCurrentAttemptNumber() {
        return currentAttemptNumber;
    }

    public void setCurrentAttemptNumber(Integer currentAttemptNumber) {
        this.currentAttemptNumber = currentAttemptNumber;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public void setSubmissionText(String submissionText) {
        this.submissionText = submissionText;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public void setGrade(BigDecimal grade) {
        this.grade = grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getGradedBy() {
        return gradedBy;
    }

    public void setGradedBy(String gradedBy) {
        this.gradedBy = gradedBy;
    }

    public LocalDateTime getGradedAt() {
        return gradedAt;
    }

    public void setGradedAt(LocalDateTime gradedAt) {
        this.gradedAt = gradedAt;
    }

    public boolean isLate() {
        return isLate;
    }

    public void setLate(boolean late) {
        isLate = late;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public List<AssignmentSubmissionAttempt> getAttempts() {
        return attempts;
    }

    public void setAttempts(List<AssignmentSubmissionAttempt> attempts) {
        this.attempts = attempts;
    }
}
