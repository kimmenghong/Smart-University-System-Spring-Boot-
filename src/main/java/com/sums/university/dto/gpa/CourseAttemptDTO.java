package com.sums.university.dto.gpa;

import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.entity.GradeCalculationStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CourseAttemptDTO {

    private Long classSectionId;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private String semester;
    private String academicYear;
    private Integer credits = 3;
    private BigDecimal finalPercentage;
    private String gradeLetter;
    private BigDecimal gradePoint;
    private EnrollmentStatus enrollmentStatus = EnrollmentStatus.ENROLLED;
    private GradeCalculationStatus calculationStatus = GradeCalculationStatus.CALCULATED;
    private boolean repeatExcluded = false;
    private String exclusionReason;
    private boolean gpaEligible = true;
    private boolean earnedCreditsEligible = true;
    private boolean published = true;

    public CourseAttemptDTO() {}

    public BigDecimal getQualityPoints() {
        if (!gpaEligible || gradePoint == null || credits == null) {
            return BigDecimal.ZERO;
        }
        return gradePoint.multiply(BigDecimal.valueOf(credits)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getClassSectionId() { return classSectionId; }
    public void setClassSectionId(Long classSectionId) { this.classSectionId = classSectionId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public String getSectionCode() { return sectionCode; }
    public void setSectionCode(String sectionCode) { this.sectionCode = sectionCode; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public BigDecimal getFinalPercentage() { return finalPercentage; }
    public void setFinalPercentage(BigDecimal finalPercentage) { this.finalPercentage = finalPercentage; }
    public String getGradeLetter() { return gradeLetter; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }
    public BigDecimal getGradePoint() { return gradePoint; }
    public void setGradePoint(BigDecimal gradePoint) { this.gradePoint = gradePoint; }
    public EnrollmentStatus getEnrollmentStatus() { return enrollmentStatus; }
    public void setEnrollmentStatus(EnrollmentStatus enrollmentStatus) { this.enrollmentStatus = enrollmentStatus; }
    public GradeCalculationStatus getCalculationStatus() { return calculationStatus; }
    public void setCalculationStatus(GradeCalculationStatus calculationStatus) { this.calculationStatus = calculationStatus; }
    public boolean isRepeatExcluded() { return repeatExcluded; }
    public void setRepeatExcluded(boolean repeatExcluded) { this.repeatExcluded = repeatExcluded; }
    public String getExclusionReason() { return exclusionReason; }
    public void setExclusionReason(String exclusionReason) { this.exclusionReason = exclusionReason; }
    public boolean isGpaEligible() { return gpaEligible; }
    public void setGpaEligible(boolean gpaEligible) { this.gpaEligible = gpaEligible; }
    public boolean isEarnedCreditsEligible() { return earnedCreditsEligible; }
    public void setEarnedCreditsEligible(boolean earnedCreditsEligible) { this.earnedCreditsEligible = earnedCreditsEligible; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
}

