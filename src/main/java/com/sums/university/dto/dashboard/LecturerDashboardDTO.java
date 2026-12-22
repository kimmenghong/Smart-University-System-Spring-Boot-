package com.sums.university.dto.dashboard;

import java.util.ArrayList;
import java.util.List;

public class LecturerDashboardDTO {

    private String lecturerName;
    private String department;
    private String currentSemester;
    private String greeting;
    private String currentTimeString;

    // Teaching Statistics
    private int totalAssignedClasses;
    private int totalCoursesTaught;
    private int totalEnrolledStudents;
    private int uniqueStudentsCount;
    private String todaysScheduledClassesDisplay;
    private String pendingGradingDisplay;
    private int pendingSubmissionsCount = 0;

    // Assigned Classes and Timetable
    private List<LecturerClassDTO> assignedClasses = new ArrayList<>();
    private List<TimetableItemDTO> timetable = new ArrayList<>();
    private List<AnnouncementDTO> announcements = new ArrayList<>();
    private int upcomingExamsCount = 0;
    private List<com.sums.university.dto.examination.ExamTimetableItemDTO> upcomingExams = new ArrayList<>();

    public LecturerDashboardDTO() {}

    public int getUpcomingExamsCount() {
        return upcomingExamsCount;
    }

    public void setUpcomingExamsCount(int upcomingExamsCount) {
        this.upcomingExamsCount = upcomingExamsCount;
    }

    public List<com.sums.university.dto.examination.ExamTimetableItemDTO> getUpcomingExams() {
        return upcomingExams;
    }

    public void setUpcomingExams(List<com.sums.university.dto.examination.ExamTimetableItemDTO> upcomingExams) {
        this.upcomingExams = upcomingExams;
    }


    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCurrentSemester() {
        return currentSemester;
    }

    public void setCurrentSemester(String currentSemester) {
        this.currentSemester = currentSemester;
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

    public int getTotalAssignedClasses() {
        return totalAssignedClasses;
    }

    public void setTotalAssignedClasses(int totalAssignedClasses) {
        this.totalAssignedClasses = totalAssignedClasses;
    }

    public int getTotalCoursesTaught() {
        return totalCoursesTaught;
    }

    public void setTotalCoursesTaught(int totalCoursesTaught) {
        this.totalCoursesTaught = totalCoursesTaught;
    }

    public int getTotalEnrolledStudents() {
        return totalEnrolledStudents;
    }

    public void setTotalEnrolledStudents(int totalEnrolledStudents) {
        this.totalEnrolledStudents = totalEnrolledStudents;
    }

    public int getUniqueStudentsCount() {
        return uniqueStudentsCount;
    }

    public void setUniqueStudentsCount(int uniqueStudentsCount) {
        this.uniqueStudentsCount = uniqueStudentsCount;
    }

    public String getTodaysScheduledClassesDisplay() {
        return todaysScheduledClassesDisplay;
    }

    public void setTodaysScheduledClassesDisplay(String todaysScheduledClassesDisplay) {
        this.todaysScheduledClassesDisplay = todaysScheduledClassesDisplay;
    }

    public String getPendingGradingDisplay() {
        return pendingGradingDisplay;
    }

    public void setPendingGradingDisplay(String pendingGradingDisplay) {
        this.pendingGradingDisplay = pendingGradingDisplay;
    }

    public int getPendingSubmissionsCount() {
        return pendingSubmissionsCount;
    }

    public void setPendingSubmissionsCount(int pendingSubmissionsCount) {
        this.pendingSubmissionsCount = pendingSubmissionsCount;
    }

    public List<LecturerClassDTO> getAssignedClasses() {
        return assignedClasses;
    }

    public void setAssignedClasses(List<LecturerClassDTO> assignedClasses) {
        this.assignedClasses = assignedClasses;
    }

    public List<TimetableItemDTO> getTimetable() {
        return timetable;
    }

    public void setTimetable(List<TimetableItemDTO> timetable) {
        this.timetable = timetable;
    }

    public Object getCurrentStudent() {
        return null;
    }

    public List<AnnouncementDTO> getAnnouncements() {
        return announcements;
    }

    public void setAnnouncements(List<AnnouncementDTO> announcements) {
        this.announcements = announcements;
    }
}
