package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "assessment_scores",
    indexes = {
        @Index(name = "idx_scores_assessment", columnList = "assessment_id"),
        @Index(name = "idx_scores_student", columnList = "student_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_score_assessment_student", columnNames = {"assessment_id", "student_id"})
    }
)
public class AssessmentScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(precision = 6, scale = 2)
    private BigDecimal score;

    @Column(name = "grading_status", length = 30)
    private String gradingStatus = "GRADED";

    @Column(name = "graded_by", length = 50)
    private String gradedBy;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Version
    @Column(name = "version")
    private Long version = 0L;

    public AssessmentScore() {}

    public AssessmentScore(Assessment assessment, Student student, BigDecimal score,
                           String gradedBy, String feedback) {
        this.assessment = assessment;
        this.student = student;
        this.score = score;
        this.gradedBy = gradedBy;
        this.gradedAt = LocalDateTime.now();
        this.feedback = feedback;
        this.gradingStatus = (score != null) ? "GRADED" : "PENDING";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Assessment getAssessment() {
        return assessment;
    }

    public void setAssessment(Assessment assessment) {
        this.assessment = assessment;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
        if (score != null) {
            this.gradingStatus = "GRADED";
        }
    }

    public String getGradingStatus() {
        return gradingStatus;
    }

    public void setGradingStatus(String gradingStatus) {
        this.gradingStatus = gradingStatus;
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

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public boolean isPublished() {
        return publishedAt != null || (assessment != null && assessment.isResultsPublished());
    }

    public BigDecimal getPercentage() {
        if (score == null || assessment == null || assessment.getMaxScore() == null
                || assessment.getMaxScore().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return score.multiply(new BigDecimal("100"))
                .divide(assessment.getMaxScore(), 2, RoundingMode.HALF_UP);
    }
}

