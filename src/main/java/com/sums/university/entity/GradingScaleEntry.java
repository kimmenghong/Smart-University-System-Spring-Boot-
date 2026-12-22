package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "grading_scale_entries",
    indexes = {
        @Index(name = "idx_scale_entries_policy", columnList = "policy_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_scale_entries_policy_letter", columnNames = {"policy_id", "grade_letter"})
    }
)
public class GradingScaleEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private GradingPolicy policy;

    @Column(name = "grade_letter", nullable = false, length = 10)
    private String gradeLetter;

    @Column(name = "min_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal minPercentage;

    @Column(name = "max_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxPercentage;

    @Column(name = "grade_point", nullable = false, precision = 4, scale = 2)
    private BigDecimal gradePoint;

    @Column(name = "passing_grade", nullable = false)
    private boolean passingGrade = true;

    @Column(length = 100)
    private String description;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    public GradingScaleEntry() {}

    public GradingScaleEntry(String gradeLetter, BigDecimal minPercentage, BigDecimal maxPercentage,
                             BigDecimal gradePoint, boolean passingGrade, String description, Integer sortOrder) {
        this.gradeLetter = gradeLetter;
        this.minPercentage = minPercentage;
        this.maxPercentage = maxPercentage;
        this.gradePoint = gradePoint;
        this.passingGrade = passingGrade;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GradingPolicy getPolicy() { return policy; }
    public void setPolicy(GradingPolicy policy) { this.policy = policy; }
    public String getGradeLetter() { return gradeLetter; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }
    public BigDecimal getMinPercentage() { return minPercentage; }
    public void setMinPercentage(BigDecimal minPercentage) { this.minPercentage = minPercentage; }
    public BigDecimal getMaxPercentage() { return maxPercentage; }
    public void setMaxPercentage(BigDecimal maxPercentage) { this.maxPercentage = maxPercentage; }
    public BigDecimal getGradePoint() { return gradePoint; }
    public void setGradePoint(BigDecimal gradePoint) { this.gradePoint = gradePoint; }
    public boolean isPassingGrade() { return passingGrade; }
    public void setPassingGrade(boolean passingGrade) { this.passingGrade = passingGrade; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}

