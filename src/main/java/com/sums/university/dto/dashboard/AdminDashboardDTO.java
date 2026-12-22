package com.sums.university.dto.dashboard;

import com.sums.university.dto.account.AccountSummaryDTO;
import com.sums.university.entity.AuditLog;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardDTO {

    private String greeting;
    private String currentTimeString;
    private String adminDisplayName;
    private UniversityStatisticsDTO statistics;
    private List<AuditLog> recentLogs = new ArrayList<>();
    private List<AccountSummaryDTO> recentUsers = new ArrayList<>();
    private List<DepartmentStatDTO> departmentStats = new ArrayList<>();
    private List<String> enrollmentSemesterLabels = new ArrayList<>();
    private List<Long> enrollmentCounts = new ArrayList<>();

    // Phase 6 Academic Operations Metrics
    private long todaysActiveClasses;
    private long totalAttendanceSessions;
    private long finalizedAttendanceSessions;
    private long pendingAttendanceSessions;
    private String attendanceRateDisplay = "Not available";
    private long upcomingExamsCount;
    private long examsThisWeek;
    private long pendingGradePublications;
    private long totalAssignments;
    private long totalSubmissions;

    public static class DepartmentStatDTO {
        private String name;
        private String code;
        private long studentCount;
        private long lecturerCount;
        private long courseCount;

        public DepartmentStatDTO() {}

        public DepartmentStatDTO(String name, String code, long studentCount, long lecturerCount, long courseCount) {
            this.name = name;
            this.code = code;
            this.studentCount = studentCount;
            this.lecturerCount = lecturerCount;
            this.courseCount = courseCount;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public long getStudentCount() {
            return studentCount;
        }

        public void setStudentCount(long studentCount) {
            this.studentCount = studentCount;
        }

        public long getLecturerCount() {
            return lecturerCount;
        }

        public void setLecturerCount(long lecturerCount) {
            this.lecturerCount = lecturerCount;
        }

        public long getCourseCount() {
            return courseCount;
        }

        public void setCourseCount(long courseCount) {
            this.courseCount = courseCount;
        }
    }

    public AdminDashboardDTO() {
        this.statistics = new UniversityStatisticsDTO();
    }

    public String getGreeting() {
        return greeting;
    }

    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }

    public String getCurrentTimeString() {
        return currentTimeString;
    }

    public void setCurrentTimeString(String currentTimeString) {
        this.currentTimeString = currentTimeString;
    }

    public String getAdminDisplayName() {
        return adminDisplayName;
    }

    public void setAdminDisplayName(String adminDisplayName) {
        this.adminDisplayName = adminDisplayName;
    }

    public UniversityStatisticsDTO getStatistics() {
        return statistics;
    }

    public void setStatistics(UniversityStatisticsDTO statistics) {
        this.statistics = statistics;
    }

    public List<AuditLog> getRecentLogs() {
        return recentLogs;
    }

    public void setRecentLogs(List<AuditLog> recentLogs) {
        this.recentLogs = recentLogs;
    }

    public List<AccountSummaryDTO> getRecentUsers() {
        return recentUsers;
    }

    public void setRecentUsers(List<AccountSummaryDTO> recentUsers) {
        this.recentUsers = recentUsers;
    }

    public List<DepartmentStatDTO> getDepartmentStats() {
        return departmentStats;
    }

    public void setDepartmentStats(List<DepartmentStatDTO> departmentStats) {
        this.departmentStats = departmentStats;
    }

    public List<String> getEnrollmentSemesterLabels() {
        return enrollmentSemesterLabels;
    }

    public void setEnrollmentSemesterLabels(List<String> enrollmentSemesterLabels) {
        this.enrollmentSemesterLabels = enrollmentSemesterLabels;
    }

    public Object getCurrentStudent() {
        return null;
    }

    public List<Long> getEnrollmentCounts() {
        return enrollmentCounts;
    }

    public void setEnrollmentCounts(List<Long> enrollmentCounts) {
        this.enrollmentCounts = enrollmentCounts;
    }

    public long getTodaysActiveClasses() {
        return todaysActiveClasses;
    }

    public void setTodaysActiveClasses(long todaysActiveClasses) {
        this.todaysActiveClasses = todaysActiveClasses;
    }

    public long getTotalAttendanceSessions() {
        return totalAttendanceSessions;
    }

    public void setTotalAttendanceSessions(long totalAttendanceSessions) {
        this.totalAttendanceSessions = totalAttendanceSessions;
    }

    public long getFinalizedAttendanceSessions() {
        return finalizedAttendanceSessions;
    }

    public void setFinalizedAttendanceSessions(long finalizedAttendanceSessions) {
        this.finalizedAttendanceSessions = finalizedAttendanceSessions;
    }

    public long getPendingAttendanceSessions() {
        return pendingAttendanceSessions;
    }

    public void setPendingAttendanceSessions(long pendingAttendanceSessions) {
        this.pendingAttendanceSessions = pendingAttendanceSessions;
    }

    public String getAttendanceRateDisplay() {
        return attendanceRateDisplay;
    }

    public void setAttendanceRateDisplay(String attendanceRateDisplay) {
        this.attendanceRateDisplay = attendanceRateDisplay;
    }

    public long getUpcomingExamsCount() {
        return upcomingExamsCount;
    }

    public void setUpcomingExamsCount(long upcomingExamsCount) {
        this.upcomingExamsCount = upcomingExamsCount;
    }

    public long getExamsThisWeek() {
        return examsThisWeek;
    }

    public void setExamsThisWeek(long examsThisWeek) {
        this.examsThisWeek = examsThisWeek;
    }


    public long getPendingGradePublications() {
        return pendingGradePublications;
    }

    public void setPendingGradePublications(long pendingGradePublications) {
        this.pendingGradePublications = pendingGradePublications;
    }

    public long getTotalAssignments() {
        return totalAssignments;
    }

    public void setTotalAssignments(long totalAssignments) {
        this.totalAssignments = totalAssignments;
    }

    public long getTotalSubmissions() {
        return totalSubmissions;
    }

    public void setTotalSubmissions(long totalSubmissions) {
        this.totalSubmissions = totalSubmissions;
    }
}
