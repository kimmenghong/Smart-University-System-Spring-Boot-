package com.sums.university.dto.grades;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class StudentCourseGradeDTO {

    private Long classSectionId;
    private String courseCode;
    private String courseTitle;
    private Integer credits;
    private String semester;
    private String sectionCode;
    private String lecturerName;
    private BigDecimal weightedScore;
    private String gradeLetter;
    private BigDecimal gradePoint;
    private boolean published;
    private com.sums.university.entity.PublicationStatus publicationStatus;
    private java.time.LocalDateTime publicationDate;
    private com.sums.university.entity.GradeCalculationStatus calculationStatus;
    private String missingComponents;
    private List<StudentAssessmentScoreDTO> assessmentScores = new ArrayList<>();

    public StudentCourseGradeDTO() {}

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public BigDecimal getWeightedScore() {
        return weightedScore;
    }

    public void setWeightedScore(BigDecimal weightedScore) {
        this.weightedScore = weightedScore;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public BigDecimal getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(BigDecimal gradePoint) {
        this.gradePoint = gradePoint;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public com.sums.university.entity.PublicationStatus getPublicationStatus() {
        return publicationStatus;
    }

    public void setPublicationStatus(com.sums.university.entity.PublicationStatus publicationStatus) {
        this.publicationStatus = publicationStatus;
    }

    public java.time.LocalDateTime getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(java.time.LocalDateTime publicationDate) {
        this.publicationDate = publicationDate;
    }

    public com.sums.university.entity.GradeCalculationStatus getCalculationStatus() {
        return calculationStatus;
    }

    public void setCalculationStatus(com.sums.university.entity.GradeCalculationStatus calculationStatus) {
        this.calculationStatus = calculationStatus;
    }

    public String getMissingComponents() {
        return missingComponents;
    }

    public void setMissingComponents(String missingComponents) {
        this.missingComponents = missingComponents;
    }

    public List<StudentAssessmentScoreDTO> getAssessmentScores() {
        return assessmentScores;
    }

    public void setAssessmentScores(List<StudentAssessmentScoreDTO> assessmentScores) {
        this.assessmentScores = assessmentScores;
    }
}
