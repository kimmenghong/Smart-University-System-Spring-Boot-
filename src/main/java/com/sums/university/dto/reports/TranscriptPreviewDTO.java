package com.sums.university.dto.reports;

import com.sums.university.dto.gpa.CumulativeGpaDTO;
import com.sums.university.dto.gpa.SemesterGpaDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TranscriptPreviewDTO {

    private Long studentId;
    private String studentCode;
    private String fullName;
    private String program = "Bachelor of Science in Computer Science";
    private String department = "Faculty of Computer Science";
    private String admissionDate = "01 Oct 2024";
    private String degreeConferred;
    private String watermark = "UNOFFICIAL TRANSCRIPT PREVIEW";

    private CumulativeGpaDTO cumulativeSummary;
    private String currentStanding = "Good Academic Standing";
    private List<SemesterGpaDTO> terms = new ArrayList<>();
    private LocalDateTime issuedAt = LocalDateTime.now();

    public TranscriptPreviewDTO() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(String admissionDate) { this.admissionDate = admissionDate; }
    public String getDegreeConferred() { return degreeConferred; }
    public void setDegreeConferred(String degreeConferred) { this.degreeConferred = degreeConferred; }
    public String getWatermark() { return watermark; }
    public void setWatermark(String watermark) { this.watermark = watermark; }
    public CumulativeGpaDTO getCumulativeSummary() { return cumulativeSummary; }
    public void setCumulativeSummary(CumulativeGpaDTO cumulativeSummary) { this.cumulativeSummary = cumulativeSummary; }
    public String getCurrentStanding() { return currentStanding; }
    public void setCurrentStanding(String currentStanding) { this.currentStanding = currentStanding; }
    public List<SemesterGpaDTO> getTerms() { return terms; }
    public void setTerms(List<SemesterGpaDTO> terms) { this.terms = terms; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
}

