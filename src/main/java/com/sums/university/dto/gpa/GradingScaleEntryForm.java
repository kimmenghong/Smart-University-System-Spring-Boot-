package com.sums.university.dto.gpa;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class GradingScaleEntryForm {

    private Long id;

    @NotBlank(message = "Grade letter is required (e.g. A, B+, F)")
    @Size(max = 10, message = "Grade letter cannot exceed 10 characters")
    private String gradeLetter;

    @NotNull(message = "Minimum percentage is required")
    @DecimalMin(value = "0.00", message = "Minimum percentage cannot be negative")
    @DecimalMax(value = "100.00", message = "Minimum percentage cannot exceed 100.00%")
    private BigDecimal minPercentage;

    @NotNull(message = "Maximum percentage is required")
    @DecimalMin(value = "0.00", message = "Maximum percentage cannot be negative")
    @DecimalMax(value = "100.00", message = "Maximum percentage cannot exceed 100.00%")
    private BigDecimal maxPercentage;

    @NotNull(message = "Grade point is required")
    @DecimalMin(value = "0.00", message = "Grade point cannot be negative")
    @DecimalMax(value = "4.00", message = "Grade point cannot exceed 4.00")
    private BigDecimal gradePoint;

    private boolean passingGrade = true;
    private String description;
    private Integer sortOrder = 0;

    public GradingScaleEntryForm() {}

    public GradingScaleEntryForm(String gradeLetter, BigDecimal minPercentage, BigDecimal maxPercentage,
                                 BigDecimal gradePoint, boolean passingGrade, String description) {
        this.gradeLetter = gradeLetter;
        this.minPercentage = minPercentage;
        this.maxPercentage = maxPercentage;
        this.gradePoint = gradePoint;
        this.passingGrade = passingGrade;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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

