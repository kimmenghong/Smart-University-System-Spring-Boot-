package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "course_grade_summaries",
    indexes = {
        @Index(name = "idx_summary_section", columnList = "class_section_id"),
        @Index(name = "idx_summary_student", columnList = "student_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_grade_summary_section_student", columnNames = {"class_section_id", "student_id"})
    }
)
public class CourseGradeSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "class_section_id", nullable = false)
    private ClassSection classSection;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "final_percentage", precision = 5, scale = 2)
    private BigDecimal finalPercentage;

    @Column(name = "letter_grade", length = 10)
    private String letterGrade;

    @Column(name = "grade_points", precision = 4, scale = 2)
    private BigDecimal gradePoints;

    @Column(name = "calculation_policy_version", length = 50)
    private String calculationPolicyVersion = "v1.0-AGU-2026";

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_status", nullable = false, length = 30)
    private GradeCalculationStatus calculationStatus = GradeCalculationStatus.INCOMPLETE;

    @Column(name = "missing_components", columnDefinition = "TEXT")
    private String missingComponents;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;

    @Version
    @Column(name = "version")
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public CourseGradeSummary() {}

    public CourseGradeSummary(ClassSection classSection, Student student, BigDecimal finalPercentage,
                              String letterGrade, BigDecimal gradePoints, GradeCalculationStatus status) {
        this.classSection = classSection;
        this.student = student;
        this.finalPercentage = finalPercentage;
        this.letterGrade = letterGrade;
        this.gradePoints = gradePoints;
        this.calculationStatus = status != null ? status : GradeCalculationStatus.INCOMPLETE;
        this.calculatedAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public BigDecimal getFinalPercentage() {
        return finalPercentage;
    }

    public void setFinalPercentage(BigDecimal finalPercentage) {
        this.finalPercentage = finalPercentage;
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public void setLetterGrade(String letterGrade) {
        this.letterGrade = letterGrade;
    }

    public BigDecimal getGradePoints() {
        return gradePoints;
    }

    public void setGradePoints(BigDecimal gradePoints) {
        this.gradePoints = gradePoints;
    }

    public String getCalculationPolicyVersion() {
        return calculationPolicyVersion;
    }

    public void setCalculationPolicyVersion(String calculationPolicyVersion) {
        this.calculationPolicyVersion = calculationPolicyVersion;
    }

    public GradeCalculationStatus getCalculationStatus() {
        return calculationStatus;
    }

    public void setCalculationStatus(GradeCalculationStatus calculationStatus) {
        this.calculationStatus = calculationStatus;
    }

    public String getMissingComponents() {
        return missingComponents;
    }

    public void setMissingComponents(String missingComponents) {
        this.missingComponents = missingComponents;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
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

    public boolean isComplete() {
        return calculationStatus != null && calculationStatus.isComplete();
    }
}

