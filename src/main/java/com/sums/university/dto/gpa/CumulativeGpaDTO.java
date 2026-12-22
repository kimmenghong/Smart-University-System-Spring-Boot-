package com.sums.university.dto.gpa;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CumulativeGpaDTO {

    private BigDecimal cgpa;
    private String cgpaDisplay = "Not Available";
    private int totalAttemptedCredits = 0;
    private int totalEarnedCredits = 0;
    private int totalGpaCredits = 0;
    private BigDecimal totalQualityPoints = BigDecimal.ZERO;
    private int transferCredits = 0;
    private String status = "OFFICIAL";
    private String gradingPolicyVersion = "AGU-STD-2026";
    private List<SemesterGpaDTO> semesters = new ArrayList<>();

    public CumulativeGpaDTO() {}

    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa;
        this.cgpaDisplay = (cgpa != null) ? String.format("%.2f", cgpa) : "Not Available";
    }
    public String getCgpaDisplay() { return cgpaDisplay; }
    public void setCgpaDisplay(String cgpaDisplay) { this.cgpaDisplay = cgpaDisplay; }
    public int getTotalAttemptedCredits() { return totalAttemptedCredits; }
    public void setTotalAttemptedCredits(int totalAttemptedCredits) { this.totalAttemptedCredits = totalAttemptedCredits; }
    public int getTotalEarnedCredits() { return totalEarnedCredits; }
    public void setTotalEarnedCredits(int totalEarnedCredits) { this.totalEarnedCredits = totalEarnedCredits; }
    public int getTotalGpaCredits() { return totalGpaCredits; }
    public void setTotalGpaCredits(int totalGpaCredits) { this.totalGpaCredits = totalGpaCredits; }
    public BigDecimal getTotalQualityPoints() { return totalQualityPoints; }
    public void setTotalQualityPoints(BigDecimal totalQualityPoints) { this.totalQualityPoints = totalQualityPoints; }
    public int getTransferCredits() { return transferCredits; }
    public void setTransferCredits(int transferCredits) { this.transferCredits = transferCredits; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGradingPolicyVersion() { return gradingPolicyVersion; }
    public void setGradingPolicyVersion(String gradingPolicyVersion) { this.gradingPolicyVersion = gradingPolicyVersion; }
    public List<SemesterGpaDTO> getSemesters() { return semesters; }
    public void setSemesters(List<SemesterGpaDTO> semesters) { this.semesters = semesters; }
}

