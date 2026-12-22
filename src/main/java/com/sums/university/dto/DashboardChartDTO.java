package com.sums.university.dto;

import java.util.List;

public class DashboardChartDTO {
    // Overall Performance (Doughnut)
    private List<String> performanceLabels;
    private List<Integer> performanceData;

    // Subject Performance (Bar)
    private List<String> subjectLabels;
    private List<Integer> subjectScores;

    // Monthly Attendance (Line)
    private List<String> attendanceMonths;
    private List<Double> attendanceRates;

    // Grade Distribution (Doughnut)
    private List<String> gradeDistributionLabels;
    private List<Integer> gradeDistributionData;

    public DashboardChartDTO() {}

    public List<String> getPerformanceLabels() {
        return performanceLabels;
    }

    public void setPerformanceLabels(List<String> performanceLabels) {
        this.performanceLabels = performanceLabels;
    }

    public List<Integer> getPerformanceData() {
        return performanceData;
    }

    public void setPerformanceData(List<Integer> performanceData) {
        this.performanceData = performanceData;
    }

    public List<String> getSubjectLabels() {
        return subjectLabels;
    }

    public void setSubjectLabels(List<String> subjectLabels) {
        this.subjectLabels = subjectLabels;
    }

    public List<Integer> getSubjectScores() {
        return subjectScores;
    }

    public void setSubjectScores(List<Integer> subjectScores) {
        this.subjectScores = subjectScores;
    }

    public List<String> getAttendanceMonths() {
        return attendanceMonths;
    }

    public void setAttendanceMonths(List<String> attendanceMonths) {
        this.attendanceMonths = attendanceMonths;
    }

    public List<Double> getAttendanceRates() {
        return attendanceRates;
    }

    public void setAttendanceRates(List<Double> attendanceRates) {
        this.attendanceRates = attendanceRates;
    }

    public List<String> getGradeDistributionLabels() {
        return gradeDistributionLabels;
    }

    public void setGradeDistributionLabels(List<String> gradeDistributionLabels) {
        this.gradeDistributionLabels = gradeDistributionLabels;
    }

    public List<Integer> getGradeDistributionData() {
        return gradeDistributionData;
    }

    public void setGradeDistributionData(List<Integer> gradeDistributionData) {
        this.gradeDistributionData = gradeDistributionData;
    }
}
