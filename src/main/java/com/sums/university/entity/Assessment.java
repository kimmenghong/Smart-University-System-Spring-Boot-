package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "assessments",
    indexes = {
        @Index(name = "idx_assessments_section", columnList = "class_section_id"),
        @Index(name = "idx_assessments_type", columnList = "type"),
        @Index(name = "idx_assessments_status", columnList = "assessment_status"),
        @Index(name = "idx_assessments_pub_status", columnList = "result_publication_status")
    }
)
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "class_section_id", nullable = false)
    private ClassSection classSection;

    @Column(name = "assessment_code", length = 50)
    private String assessmentCode;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AssessmentType type = AssessmentType.QUIZ;

    @Column(name = "max_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal maxScore = new BigDecimal("100.00");

    @Column(name = "weight_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal weightPercentage = new BigDecimal("20.00");

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(nullable = false)
    private boolean published = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "assessment_status", nullable = false, length = 30)
    private AssessmentStatus status = AssessmentStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_publication_status", nullable = false, length = 30)
    private ResultPublicationStatus publicationStatus = ResultPublicationStatus.UNPUBLISHED;

    @Column(name = "created_by", length = 80)
    private String createdBy;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @OneToOne(mappedBy = "assessment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ExaminationSchedule examinationSchedule;

    @Version
    @Column(name = "version")
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Assessment() {}

    public Assessment(ClassSection classSection, String title, AssessmentType type,
                      BigDecimal maxScore, BigDecimal weightPercentage,
                      LocalDateTime dueDate, String instructions) {
        this.classSection = classSection;
        this.title = title;
        this.type = type != null ? type : AssessmentType.QUIZ;
        this.maxScore = maxScore != null ? maxScore : new BigDecimal("100.00");
        this.weightPercentage = weightPercentage != null ? weightPercentage : new BigDecimal("20.00");
        this.dueDate = dueDate;
        this.instructions = instructions;
        this.description = instructions;
        this.published = false;
        this.status = AssessmentStatus.DRAFT;
        this.publicationStatus = ResultPublicationStatus.UNPUBLISHED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Assessment(ClassSection classSection, String assessmentCode, String title,
                      String description, AssessmentType type, BigDecimal maxScore,
                      BigDecimal weightPercentage, LocalDateTime dueDate, String instructions,
                      String createdBy) {
        this.classSection = classSection;
        this.assessmentCode = assessmentCode;
        this.title = title;
        this.description = description;
        this.type = type != null ? type : AssessmentType.QUIZ;
        this.maxScore = maxScore != null ? maxScore : new BigDecimal("100.00");
        this.weightPercentage = weightPercentage != null ? weightPercentage : new BigDecimal("20.00");
        this.dueDate = dueDate;
        this.instructions = instructions;
        this.createdBy = createdBy;
        this.published = false;
        this.status = AssessmentStatus.DRAFT;
        this.publicationStatus = ResultPublicationStatus.UNPUBLISHED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = AssessmentStatus.DRAFT;
        }
        if (publicationStatus == null) {
            publicationStatus = published ? ResultPublicationStatus.PUBLISHED : ResultPublicationStatus.UNPUBLISHED;
        }
        if (assessmentCode == null || assessmentCode.isBlank()) {
            String prefix = (type != null) ? type.name().substring(0, Math.min(3, type.name().length())) : "ASM";
            assessmentCode = prefix + "-" + System.currentTimeMillis() % 100000;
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

    public String getAssessmentCode() {
        return assessmentCode;
    }

    public void setAssessmentCode(String assessmentCode) {
        this.assessmentCode = assessmentCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description != null ? description : instructions;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        this.type = type;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getWeightPercentage() {
        return weightPercentage;
    }

    public void setWeightPercentage(BigDecimal weightPercentage) {
        this.weightPercentage = weightPercentage;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isPublished() {
        return published || publicationStatus == ResultPublicationStatus.PUBLISHED;
    }

    public void setPublished(boolean published) {
        this.published = published;
        this.publicationStatus = published ? ResultPublicationStatus.PUBLISHED : ResultPublicationStatus.UNPUBLISHED;
    }

    public AssessmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssessmentStatus status) {
        this.status = status;
    }

    public ResultPublicationStatus getPublicationStatus() {
        return publicationStatus;
    }

    public void setPublicationStatus(ResultPublicationStatus publicationStatus) {
        this.publicationStatus = publicationStatus;
        this.published = (publicationStatus == ResultPublicationStatus.PUBLISHED);
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getInstructions() {
        return instructions != null ? instructions : description;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public ExaminationSchedule getExaminationSchedule() {
        return examinationSchedule;
    }

    public void setExaminationSchedule(ExaminationSchedule examinationSchedule) {
        this.examinationSchedule = examinationSchedule;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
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

    // Helper display methods
    public boolean isDraft() {
        return status == AssessmentStatus.DRAFT;
    }

    public boolean isScheduled() {
        return status == AssessmentStatus.SCHEDULED;
    }

    public boolean isActive() {
        return status == AssessmentStatus.ACTIVE;
    }

    public boolean isCompleted() {
        return status == AssessmentStatus.COMPLETED;
    }

    public boolean isCancelled() {
        return status == AssessmentStatus.CANCELLED;
    }

    public boolean isResultsPublished() {
        return publicationStatus == ResultPublicationStatus.PUBLISHED;
    }

    public String getFormattedDueDate() {
        if (dueDate == null) return "No due date";
        return dueDate.format(DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy • hh:mm a"));
    }
}

