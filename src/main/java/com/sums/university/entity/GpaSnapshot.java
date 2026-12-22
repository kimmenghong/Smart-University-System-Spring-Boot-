package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "gpa_snapshots",
    indexes = {
        @Index(name = "idx_gpa_snapshots_student", columnList = "student_id"),
        @Index(name = "idx_gpa_snapshots_period", columnList = "academic_year, semester")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_gpa_snapshot_student_period", columnNames = {"student_id", "academic_year", "semester"})
    }
)
public class GpaSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false, length = 50)
    private String semester;

    @Column(name = "academic_year", nullable = false, length = 30)
    private String academicYear;

    @Column(name = "semester_gpa", precision = 4, scale = 2)
    private BigDecimal semesterGpa;

    @Column(name = "cumulative_gpa", precision = 4, scale = 2)
    private BigDecimal cumulativeGpa;

    @Column(name = "attempted_credits", nullable = false)
    private Integer attemptedCredits = 0;

    @Column(name = "earned_credits", nullable = false)
    private Integer earnedCredits = 0;

    @Column(name = "gpa_credits", nullable = false)
    private Integer gpaCredits = 0;

    @Column(name = "total_quality_points", precision = 8, scale = 2)
    private BigDecimal totalQualityPoints = BigDecimal.ZERO;

    @Column(name = "grading_policy_version", length = 50)
    private String gradingPolicyVersion = "AGU-STD-2026";

    @Column(name = "source_grade_revision")
    private Long sourceGradeRevision;

    @Column(name = "calculation_status", nullable = false, length = 30)
    private String calculationStatus = "OFFICIAL"; // OFFICIAL, PROVISIONAL, PENDING

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt = LocalDateTime.now();

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Version
    @Column(name = "version")
    private Long version = 0L;

    public GpaSnapshot() {}

    public GpaSnapshot(Student student, String semester, String academicYear,
                       BigDecimal semesterGpa, BigDecimal cumulativeGpa,
                       Integer attemptedCredits, Integer earnedCredits, Integer gpaCredits,
                       BigDecimal totalQualityPoints, String gradingPolicyVersion) {
        this.student = student;
        this.semester = semester;
        this.academicYear = academicYear;
        this.semesterGpa = semesterGpa;
        this.cumulativeGpa = cumulativeGpa;
        this.attemptedCredits = attemptedCredits != null ? attemptedCredits : 0;
        this.earnedCredits = earnedCredits != null ? earnedCredits : 0;
        this.gpaCredits = gpaCredits != null ? gpaCredits : 0;
        this.totalQualityPoints = totalQualityPoints != null ? totalQualityPoints : BigDecimal.ZERO;
        this.gradingPolicyVersion = gradingPolicyVersion != null ? gradingPolicyVersion : "AGU-STD-2026";
        this.calculationStatus = "OFFICIAL";
        this.calculatedAt = LocalDateTime.now();
        this.publishedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public BigDecimal getSemesterGpa() { return semesterGpa; }
    public void setSemesterGpa(BigDecimal semesterGpa) { this.semesterGpa = semesterGpa; }
    public BigDecimal getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(BigDecimal cumulativeGpa) { this.cumulativeGpa = cumulativeGpa; }
    public Integer getAttemptedCredits() { return attemptedCredits; }
    public void setAttemptedCredits(Integer attemptedCredits) { this.attemptedCredits = attemptedCredits; }
    public Integer getEarnedCredits() { return earnedCredits; }
    public void setEarnedCredits(Integer earnedCredits) { this.earnedCredits = earnedCredits; }
    public Integer getGpaCredits() { return gpaCredits; }
    public void setGpaCredits(Integer gpaCredits) { this.gpaCredits = gpaCredits; }
    public BigDecimal getTotalQualityPoints() { return totalQualityPoints; }
    public void setTotalQualityPoints(BigDecimal totalQualityPoints) { this.totalQualityPoints = totalQualityPoints; }
    public String getGradingPolicyVersion() { return gradingPolicyVersion; }
    public void setGradingPolicyVersion(String gradingPolicyVersion) { this.gradingPolicyVersion = gradingPolicyVersion; }
    public Long getSourceGradeRevision() { return sourceGradeRevision; }
    public void setSourceGradeRevision(Long sourceGradeRevision) { this.sourceGradeRevision = sourceGradeRevision; }
    public String getCalculationStatus() { return calculationStatus; }
    public void setCalculationStatus(String calculationStatus) { this.calculationStatus = calculationStatus; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}

