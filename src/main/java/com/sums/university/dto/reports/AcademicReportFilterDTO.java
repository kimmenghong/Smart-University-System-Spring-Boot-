package com.sums.university.dto.reports;

import com.sums.university.entity.AcademicStandingStatus;

import java.math.BigDecimal;

public class AcademicReportFilterDTO {

    private String studentQuery;
    private String department;
    private String academicYear;
    private String semester;
    private AcademicStandingStatus standing;
    private BigDecimal minCgpa;
    private BigDecimal maxCgpa;

    public AcademicReportFilterDTO() {}

    public String getStudentQuery() { return studentQuery; }
    public void setStudentQuery(String studentQuery) { this.studentQuery = studentQuery; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public AcademicStandingStatus getStanding() { return standing; }
    public void setStanding(AcademicStandingStatus standing) { this.standing = standing; }
    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }
    public BigDecimal getMaxCgpa() { return maxCgpa; }
    public void setMaxCgpa(BigDecimal maxCgpa) { this.maxCgpa = maxCgpa; }
}

