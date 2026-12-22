package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "assignments",
    indexes = {
        @Index(name = "idx_assignments_section", columnList = "class_section_id"),
        @Index(name = "idx_assignments_status", columnList = "status"),
        @Index(name = "idx_assignments_type", columnList = "assignment_type")
    }
)
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "class_section_id", nullable = false)
    private ClassSection classSection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id")
    private Assessment assessment;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_type", nullable = false, length = 50)
    private AssignmentType assignmentType = AssignmentType.HOMEWORK;

    @Column(name = "opening_at")
    private LocalDateTime openingAt;

    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;

    @Column(name = "closing_at")
    private LocalDateTime closingAt;

    @Column(name = "max_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal maxScore = new BigDecimal("100.00");

    @Enumerated(EnumType.STRING)
    @Column(name = "submission_type", nullable = false, length = 50)
    private SubmissionType submissionType = SubmissionType.BOTH;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AssignmentStatus status = AssignmentStatus.DRAFT;

    @Column(name = "allow_late_submission", nullable = false)
    private Boolean allowLateSubmission = false;

    @Column(name = "late_policy_code", length = 50)
    private String latePolicyCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by")
    private User publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Version
    @Column(name = "version")
    private Long version = 0L;

    @OneToMany(mappedBy = "assignment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("uploadedAt ASC")
    private List<AssignmentAttachment> attachments = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Assignment() {}

    public Assignment(ClassSection classSection, String title, String description,
                      LocalDateTime dueAt, BigDecimal maxScore, SubmissionType submissionType,
                      AssignmentStatus status, User createdBy) {
        this.classSection = classSection;
        this.title = title;
        this.description = description;
        this.instructions = description;
        this.dueAt = dueAt;
        this.maxScore = maxScore != null ? maxScore : new BigDecimal("100.00");
        this.submissionType = submissionType != null ? submissionType : SubmissionType.BOTH;
        this.status = status != null ? status : AssignmentStatus.DRAFT;
        this.assignmentType = AssignmentType.HOMEWORK;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Assignment(ClassSection classSection, String title, String description, String instructions,
                      AssignmentType assignmentType, LocalDateTime openingAt, LocalDateTime dueAt,
                      LocalDateTime closingAt, BigDecimal maxScore, SubmissionType submissionType,
                      AssignmentStatus status, Boolean allowLateSubmission, String latePolicyCode,
                      Assessment assessment, User createdBy) {
        this.classSection = classSection;
        this.title = title;
        this.description = description;
        this.instructions = instructions;
        this.assignmentType = assignmentType != null ? assignmentType : AssignmentType.HOMEWORK;
        this.openingAt = openingAt;
        this.dueAt = dueAt;
        this.closingAt = closingAt;
        this.maxScore = maxScore != null ? maxScore : new BigDecimal("100.00");
        this.submissionType = submissionType != null ? submissionType : SubmissionType.BOTH;
        this.status = status != null ? status : AssignmentStatus.DRAFT;
        this.allowLateSubmission = allowLateSubmission != null ? allowLateSubmission : false;
        this.latePolicyCode = latePolicyCode;
        this.assessment = assessment;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
        if (assignmentType == null) {
            assignmentType = AssignmentType.HOMEWORK;
        }
        if (allowLateSubmission == null) {
            allowLateSubmission = false;
        }
        if (instructions == null && description != null) {
            instructions = description;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ClassSection getClassSection() {
        return classSection;
    }

    public void setClassSection(ClassSection classSection) {
        this.classSection = classSection;
    }

    public Assessment getAssessment() {
        return assessment;
    }

    public void setAssessment(Assessment assessment) {
        this.assessment = assessment;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public AssignmentType getAssignmentType() {
        return assignmentType;
    }

    public void setAssignmentType(AssignmentType assignmentType) {
        this.assignmentType = assignmentType;
    }

    public LocalDateTime getOpeningAt() {
        return openingAt;
    }

    public void setOpeningAt(LocalDateTime openingAt) {
        this.openingAt = openingAt;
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

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public SubmissionType getSubmissionType() {
        return submissionType;
    }

    public void setSubmissionType(SubmissionType submissionType) {
        this.submissionType = submissionType;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public Boolean getAllowLateSubmission() {
        return allowLateSubmission != null && allowLateSubmission;
    }

    public boolean isAllowLateSubmission() {
        return allowLateSubmission != null && allowLateSubmission;
    }

    public void setAllowLateSubmission(Boolean allowLateSubmission) {
        this.allowLateSubmission = allowLateSubmission;
    }

    public String getLatePolicyCode() {
        return latePolicyCode;
    }

    public void setLatePolicyCode(String latePolicyCode) {
        this.latePolicyCode = latePolicyCode;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public User getPublishedBy() {
        return publishedBy;
    }

    public void setPublishedBy(User publishedBy) {
        this.publishedBy = publishedBy;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public List<AssignmentAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AssignmentAttachment> attachments) {
        this.attachments = attachments;
    }

    public void addAttachment(AssignmentAttachment attachment) {
        if (attachment != null) {
            attachments.add(attachment);
            attachment.setAssignment(this);
        }
    }

    public void removeAttachment(AssignmentAttachment attachment) {
        if (attachment != null) {
            attachments.remove(attachment);
            attachment.setAssignment(null);
        }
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
