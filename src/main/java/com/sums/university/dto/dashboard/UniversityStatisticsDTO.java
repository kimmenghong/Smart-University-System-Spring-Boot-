package com.sums.university.dto.dashboard;

public class UniversityStatisticsDTO {

    // 10 Core University Metrics (Real MySQL values where supported, honest status where modular tables are pending)
    private long totalStudents;
    private long totalLecturers;
    private long totalDepartments;
    private long totalCourses;
    private long activeAcademicYears;
    private long activeSemesters;
    private long totalClassSections;
    private long totalEnrollments;
    private long activeUserAccounts;
    private long pendingAccountApprovals;

    // Account Status Summary
    private long totalUsers;
    private long activeUsers;
    private long disabledUsers;
    private long pendingVerificationUsers;
    private long unlinkedStudentUsers;
    private long lockedAccounts;
    private long administratorAccounts;
    private long lecturerAccounts;
    private long studentAccounts;

    public UniversityStatisticsDTO() {}

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalLecturers() {
        return totalLecturers;
    }

    public void setTotalLecturers(long totalLecturers) {
        this.totalLecturers = totalLecturers;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public long getActiveAcademicYears() {
        return activeAcademicYears;
    }

    public void setActiveAcademicYears(long activeAcademicYears) {
        this.activeAcademicYears = activeAcademicYears;
    }

    public long getActiveSemesters() {
        return activeSemesters;
    }

    public void setActiveSemesters(long activeSemesters) {
        this.activeSemesters = activeSemesters;
    }

    public long getTotalClassSections() {
        return totalClassSections;
    }

    public void setTotalClassSections(long totalClassSections) {
        this.totalClassSections = totalClassSections;
    }

    public long getTotalEnrollments() {
        return totalEnrollments;
    }

    public void setTotalEnrollments(long totalEnrollments) {
        this.totalEnrollments = totalEnrollments;
    }

    public long getActiveUserAccounts() {
        return activeUserAccounts;
    }

    public void setActiveUserAccounts(long activeUserAccounts) {
        this.activeUserAccounts = activeUserAccounts;
    }

    public long getPendingAccountApprovals() {
        return pendingAccountApprovals;
    }

    public void setPendingAccountApprovals(long pendingAccountApprovals) {
        this.pendingAccountApprovals = pendingAccountApprovals;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }

    public long getDisabledUsers() {
        return disabledUsers;
    }

    public void setDisabledUsers(long disabledUsers) {
        this.disabledUsers = disabledUsers;
    }

    public long getPendingVerificationUsers() {
        return pendingVerificationUsers;
    }

    public void setPendingVerificationUsers(long pendingVerificationUsers) {
        this.pendingVerificationUsers = pendingVerificationUsers;
    }

    public long getUnlinkedStudentUsers() {
        return unlinkedStudentUsers;
    }

    public void setUnlinkedStudentUsers(long unlinkedStudentUsers) {
        this.unlinkedStudentUsers = unlinkedStudentUsers;
    }

    public long getLockedAccounts() {
        return lockedAccounts;
    }

    public void setLockedAccounts(long lockedAccounts) {
        this.lockedAccounts = lockedAccounts;
    }

    public long getAdministratorAccounts() {
        return administratorAccounts;
    }

    public void setAdministratorAccounts(long administratorAccounts) {
        this.administratorAccounts = administratorAccounts;
    }

    public long getLecturerAccounts() {
        return lecturerAccounts;
    }

    public void setLecturerAccounts(long lecturerAccounts) {
        this.lecturerAccounts = lecturerAccounts;
    }

    public long getStudentAccounts() {
        return studentAccounts;
    }

    public void setStudentAccounts(long studentAccounts) {
        this.studentAccounts = studentAccounts;
    }
}
