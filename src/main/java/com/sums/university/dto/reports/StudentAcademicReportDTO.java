package com.sums.university.dto.reports;

import com.sums.university.dto.gpa.CourseAttemptDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudentAcademicReportDTO {

    private Long studentId;
    private String studentCode;
    private String fullName;
    private String email;
    private String department;
    private String program = "Bachelor of Science in Computer Science";
    private String semester;
    private String academicYear;

    private BigDecimal semesterGpa;
    private BigDecimal cumulativeGpa;
    private int semesterAttemptedCredits;
    private int semesterEarnedCredits;
    private int cumulativeAttemptedCredits;
    private int cumulativeEarnedCredits;
    private String academicStanding;

    private List<CourseAttemptDTO> courses = new ArrayList<>();
    private LocalDateTime generatedAt = LocalDateTime.now();
    private String reportType = "Semester Grade Report";
    private boolean official = false;

    public StudentAcademicReportDTO() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public BigDecimal getSemesterGpa() { return semesterGpa; }
    public void setSemesterGpa(BigDecimal semesterGpa) { this.semesterGpa = semesterGpa; }
    public BigDecimal getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(BigDecimal cumulativeGpa) { this.cumulativeGpa = cumulativeGpa; }
    public int getSemesterAttemptedCredits() { return semesterAttemptedCredits; }
    public void setSemesterAttemptedCredits(int semesterAttemptedCredits) { this.semesterAttemptedCredits = semesterAttemptedCredits; }
    public int getSemesterEarnedCredits() { return semesterEarnedCredits; }
    public void setSemesterEarnedCredits(int semesterEarnedCredits) { this.semesterEarnedCredits = semesterEarnedCredits; }
    public int getCumulativeAttemptedCredits() { return cumulativeAttemptedCredits; }
    public void setCumulativeAttemptedCredits(int cumulativeAttemptedCredits) { this.cumulativeAttemptedCredits = cumulativeAttemptedCredits; }
    public int getCumulativeEarnedCredits() { return cumulativeEarnedCredits; }
    public void setCumulativeEarnedCredits(int cumulativeEarnedCredits) { this.cumulativeEarnedCredits = cumulativeEarnedCredits; }
    public String getAcademicStanding() { return academicStanding; }
    public void setAcademicStanding(String academicStanding) { this.academicStanding = academicStanding; }
    public List<CourseAttemptDTO> getCourses() { return courses; }
    public void setCourses(List<CourseAttemptDTO> courses) { this.courses = courses; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public boolean isOfficial() { return official; }
    public void setOfficial(boolean official) { this.official = official; }
}

