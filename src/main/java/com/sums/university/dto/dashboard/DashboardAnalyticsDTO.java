package com.sums.university.dto.dashboard;

import java.util.List;

public class DashboardAnalyticsDTO {
    private boolean hasData;
    private String emptyStateMessage;

    // Performance Doughnut
    private List<String> performanceLabels;
    private List<Integer> performanceData;

    // Subject Scores Horizontal Bar
    private List<String> subjectLabels;
    private List<Integer> subjectScores;

    // Monthly Attendance Line
    private List<String> attendanceMonths;
    private List<Double> attendanceRates;

    // Grade Distribution Doughnut
    private List<String> gradeDistributionLabels;
    private List<Integer> gradeDistributionData;

    public DashboardAnalyticsDTO() {}

    public boolean isHasData() { return hasData; }
    public void setHasData(boolean hasData) { this.hasData = hasData; }

    public String getEmptyStateMessage() { return emptyStateMessage; }
    public void setEmptyStateMessage(String emptyStateMessage) { this.emptyStateMessage = emptyStateMessage; }

    public List<String> getPerformanceLabels() { return performanceLabels; }
    public void setPerformanceLabels(List<String> performanceLabels) { this.performanceLabels = performanceLabels; }

    public List<Integer> getPerformanceData() { return performanceData; }
    public void setPerformanceData(List<Integer> performanceData) { this.performanceData = performanceData; }

    public List<String> getSubjectLabels() { return subjectLabels; }
    public void setSubjectLabels(List<String> subjectLabels) { this.subjectLabels = subjectLabels; }

    public List<Integer> getSubjectScores() { return subjectScores; }
    public void setSubjectScores(List<Integer> subjectScores) { this.subjectScores = subjectScores; }

    public List<String> getAttendanceMonths() { return attendanceMonths; }
    public void setAttendanceMonths(List<String> attendanceMonths) { this.attendanceMonths = attendanceMonths; }

    public List<Double> getAttendanceRates() { return attendanceRates; }
    public void setAttendanceRates(List<Double> attendanceRates) { this.attendanceRates = attendanceRates; }

    public List<String> getGradeDistributionLabels() { return gradeDistributionLabels; }
    public void setGradeDistributionLabels(List<String> gradeDistributionLabels) { this.gradeDistributionLabels = gradeDistributionLabels; }

    public List<Integer> getGradeDistributionData() { return gradeDistributionData; }
    public void setGradeDistributionData(List<Integer> gradeDistributionData) { this.gradeDistributionData = gradeDistributionData; }
}
