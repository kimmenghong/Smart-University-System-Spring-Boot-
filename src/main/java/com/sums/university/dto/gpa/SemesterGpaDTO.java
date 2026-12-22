package com.sums.university.dto.gpa;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SemesterGpaDTO {

    private String semester;
    private String academicYear;
    private BigDecimal gpa;
    private String gpaDisplay = "Not Available";
    private int attemptedCredits = 0;
    private int earnedCredits = 0;
    private int gpaCredits = 0;
    private BigDecimal totalQualityPoints = BigDecimal.ZERO;
    private String status = "OFFICIAL"; // OFFICIAL, PROVISIONAL, PENDING
    private List<CourseAttemptDTO> courses = new ArrayList<>();

    public SemesterGpaDTO() {}

    public SemesterGpaDTO(String semester, String academicYear) {
        this.semester = semester;
        this.academicYear = academicYear;
    }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) {
        this.gpa = gpa;
        this.gpaDisplay = (gpa != null) ? String.format("%.2f", gpa) : "Not Available";
    }
    public String getGpaDisplay() { return gpaDisplay; }
    public void setGpaDisplay(String gpaDisplay) { this.gpaDisplay = gpaDisplay; }
    public int getAttemptedCredits() { return attemptedCredits; }
    public void setAttemptedCredits(int attemptedCredits) { this.attemptedCredits = attemptedCredits; }
    public int getEarnedCredits() { return earnedCredits; }
    public void setEarnedCredits(int earnedCredits) { this.earnedCredits = earnedCredits; }
    public int getGpaCredits() { return gpaCredits; }
    public void setGpaCredits(int gpaCredits) { this.gpaCredits = gpaCredits; }
    public BigDecimal getTotalQualityPoints() { return totalQualityPoints; }
    public void setTotalQualityPoints(BigDecimal totalQualityPoints) { this.totalQualityPoints = totalQualityPoints; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<CourseAttemptDTO> getCourses() { return courses; }
    public void setCourses(List<CourseAttemptDTO> courses) { this.courses = courses; }
}

