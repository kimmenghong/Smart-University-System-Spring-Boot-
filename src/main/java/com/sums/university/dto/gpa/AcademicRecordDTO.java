package com.sums.university.dto.gpa;

import java.util.ArrayList;
import java.util.List;

public class AcademicRecordDTO {

    private Long studentId;
    private String studentCode;
    private String fullName;
    private String department;
    private String program = "Bachelor of Science in Computer Science";
    private String currentSemester;
    private String currentAcademicYear;

    private CumulativeGpaDTO cumulativeGpa;
    private AcademicStandingDTO standing;
    private List<SemesterGpaDTO> semesterRecords = new ArrayList<>();

    public AcademicRecordDTO() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(String currentSemester) { this.currentSemester = currentSemester; }
    public String getCurrentAcademicYear() { return currentAcademicYear; }
    public void setCurrentAcademicYear(String currentAcademicYear) { this.currentAcademicYear = currentAcademicYear; }
    public CumulativeGpaDTO getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(CumulativeGpaDTO cumulativeGpa) { this.cumulativeGpa = cumulativeGpa; }
    public AcademicStandingDTO getStanding() { return standing; }
    public void setStanding(AcademicStandingDTO standing) { this.standing = standing; }
    public List<SemesterGpaDTO> getSemesterRecords() { return semesterRecords; }
    public void setSemesterRecords(List<SemesterGpaDTO> semesterRecords) { this.semesterRecords = semesterRecords; }
}

