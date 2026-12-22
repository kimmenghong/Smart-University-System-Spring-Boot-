package com.sums.university.dto.grades;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GPAResultDTO {

    private BigDecimal semesterGPA;
    private BigDecimal cumulativeGPA;
    private String semesterGpaDisplay;
    private String cumulativeGpaDisplay;
    private int totalAttemptedCredits;
    private int totalEarnedCredits;
    private String academicStanding;
    private List<StudentCourseGradeDTO> courses = new ArrayList<>();

    public GPAResultDTO() {
        this.semesterGpaDisplay = "Not available";
        this.cumulativeGpaDisplay = "Not available";
        this.academicStanding = "Good Standing";
    }

    public BigDecimal getSemesterGPA() {
        return semesterGPA;
    }

    public void setSemesterGPA(BigDecimal semesterGPA) {
        this.semesterGPA = semesterGPA;
        this.semesterGpaDisplay = (semesterGPA != null) ? String.format("%.2f", semesterGPA) : "Not available";
    }

    public BigDecimal getCumulativeGPA() {
        return cumulativeGPA;
    }

    public void setCumulativeGPA(BigDecimal cumulativeGPA) {
        this.cumulativeGPA = cumulativeGPA;
        this.cumulativeGpaDisplay = (cumulativeGPA != null) ? String.format("%.2f", cumulativeGPA) : "Not available";
    }

    public String getSemesterGpaDisplay() {
        return semesterGpaDisplay;
    }

    public void setSemesterGpaDisplay(String semesterGpaDisplay) {
        this.semesterGpaDisplay = semesterGpaDisplay;
    }

    public String getCumulativeGpaDisplay() {
        return cumulativeGpaDisplay;
    }

    public void setCumulativeGpaDisplay(String cumulativeGpaDisplay) {
        this.cumulativeGpaDisplay = cumulativeGpaDisplay;
    }

    public int getTotalAttemptedCredits() {
        return totalAttemptedCredits;
    }

    public int getAttemptedCredits() {
        return totalAttemptedCredits;
    }

    public void setTotalAttemptedCredits(int totalAttemptedCredits) {
        this.totalAttemptedCredits = totalAttemptedCredits;
    }

    public int getTotalEarnedCredits() {
        return totalEarnedCredits;
    }

    public int getEarnedCredits() {
        return totalEarnedCredits;
    }

    public void setTotalEarnedCredits(int totalEarnedCredits) {
        this.totalEarnedCredits = totalEarnedCredits;
    }

    public String getAcademicStanding() {
        return academicStanding;
    }

    public void setAcademicStanding(String academicStanding) {
        this.academicStanding = academicStanding;
    }

    public List<StudentCourseGradeDTO> getCourses() {
        return courses;
    }

    public void setCourses(List<StudentCourseGradeDTO> courses) {
        this.courses = courses;
    }
}
