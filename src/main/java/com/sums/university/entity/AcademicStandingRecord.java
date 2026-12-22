package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "academic_standing_records",
    indexes = {
        @Index(name = "idx_standing_records_student", columnList = "student_id"),
        @Index(name = "idx_standing_records_period", columnList = "academic_year, semester")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_standing_student_period", columnNames = {"student_id", "academic_year", "semester"})
    }
)
public class AcademicStandingRecord {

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AcademicStandingStatus standing;

    @Column(name = "action_required", length = 255)
    private String actionRequired;

    @Column(name = "evaluated_by", length = 100)
    private String evaluatedBy = "SYSTEM";

    @Column(name = "evaluated_at", nullable = false)
    private LocalDateTime evaluatedAt = LocalDateTime.now();

    public AcademicStandingRecord() {}

    public AcademicStandingRecord(Student student, String semester, String academicYear,
                                  BigDecimal semesterGpa, BigDecimal cumulativeGpa,
                                  AcademicStandingStatus standing, String actionRequired, String evaluatedBy) {
        this.student = student;
        this.semester = semester;
        this.academicYear = academicYear;
        this.semesterGpa = semesterGpa;
        this.cumulativeGpa = cumulativeGpa;
        this.standing = standing;
        this.actionRequired = actionRequired;
        this.evaluatedBy = (evaluatedBy != null) ? evaluatedBy : "SYSTEM";
        this.evaluatedAt = LocalDateTime.now();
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
    public AcademicStandingStatus getStanding() { return standing; }
    public void setStanding(AcademicStandingStatus standing) { this.standing = standing; }
    public String getActionRequired() { return actionRequired; }
    public void setActionRequired(String actionRequired) { this.actionRequired = actionRequired; }
    public String getEvaluatedBy() { return evaluatedBy; }
    public void setEvaluatedBy(String evaluatedBy) { this.evaluatedBy = evaluatedBy; }
    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }
}

