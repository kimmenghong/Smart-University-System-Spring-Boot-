package com.sums.university.dto;

import java.util.List;

public class DashboardSummaryDTO {
    // Greeting & User
    private String greeting;
    private String studentName;
    private String studentRole;
    private String welcomeMessage;

    // Stat Cards
    private String todaysClassesCount;
    private String nextClassText;
    private String attendancePercentage;
    private String attendanceStatus;
    private String overallGrade;
    private String gradeStanding;
    private String classRank;
    private String classRankContext;
    private String gpa;
    private String gpaChange;
    private long totalStudents; // Real MySQL count

    // Widgets
    private List<SubjectProgressDTO> subjects;
    private List<HomeworkSummaryDTO> homeworkList;
    private List<ExamScheduleDTO> exams;
    private List<StudyMaterialDTO> studyMaterials;
    private List<TimetableItemDTO> todayTimetable;
    private List<AnnouncementDTO> announcements;
    private List<UpcomingTaskDTO> upcomingTasks;

    // Fee Info
    private String feeSemester;
    private String feeAmountDue;
    private String feeDueDate;
    private String feeStatus;

    // Chart Data
    private DashboardChartDTO charts;

    public DashboardSummaryDTO() {}

    public String getGreeting() {
        return greeting;
    }

    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentRole() {
        return studentRole;
    }

    public void setStudentRole(String studentRole) {
        this.studentRole = studentRole;
    }

    public String getWelcomeMessage() {
        return welcomeMessage;
    }

    public void setWelcomeMessage(String welcomeMessage) {
        this.welcomeMessage = welcomeMessage;
    }

    public String getTodaysClassesCount() {
        return todaysClassesCount;
    }

    public void setTodaysClassesCount(String todaysClassesCount) {
        this.todaysClassesCount = todaysClassesCount;
    }

    public String getNextClassText() {
        return nextClassText;
    }

    public void setNextClassText(String nextClassText) {
        this.nextClassText = nextClassText;
    }

    public String getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(String attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public String getOverallGrade() {
        return overallGrade;
    }

    public void setOverallGrade(String overallGrade) {
        this.overallGrade = overallGrade;
    }

    public String getGradeStanding() {
        return gradeStanding;
    }

    public void setGradeStanding(String gradeStanding) {
        this.gradeStanding = gradeStanding;
    }

    public String getClassRank() {
        return classRank;
    }

    public void setClassRank(String classRank) {
        this.classRank = classRank;
    }

    public String getClassRankContext() {
        return classRankContext;
    }

    public void setClassRankContext(String classRankContext) {
        this.classRankContext = classRankContext;
    }

    public String getGpa() {
        return gpa;
    }

    public void setGpa(String gpa) {
        this.gpa = gpa;
    }

    public String getGpaChange() {
        return gpaChange;
    }

    public void setGpaChange(String gpaChange) {
        this.gpaChange = gpaChange;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public List<SubjectProgressDTO> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<SubjectProgressDTO> subjects) {
        this.subjects = subjects;
    }

    public List<HomeworkSummaryDTO> getHomeworkList() {
        return homeworkList;
    }

    public void setHomeworkList(List<HomeworkSummaryDTO> homeworkList) {
        this.homeworkList = homeworkList;
    }

    public List<ExamScheduleDTO> getExams() {
        return exams;
    }

    public void setExams(List<ExamScheduleDTO> exams) {
        this.exams = exams;
    }

    public List<StudyMaterialDTO> getStudyMaterials() {
        return studyMaterials;
    }

    public void setStudyMaterials(List<StudyMaterialDTO> studyMaterials) {
        this.studyMaterials = studyMaterials;
    }

    public List<TimetableItemDTO> getTodayTimetable() {
        return todayTimetable;
    }

    public void setTodayTimetable(List<TimetableItemDTO> todayTimetable) {
        this.todayTimetable = todayTimetable;
    }

    public List<AnnouncementDTO> getAnnouncements() {
        return announcements;
    }

    public void setAnnouncements(List<AnnouncementDTO> announcements) {
        this.announcements = announcements;
    }

    public List<UpcomingTaskDTO> getUpcomingTasks() {
        return upcomingTasks;
    }

    public void setUpcomingTasks(List<UpcomingTaskDTO> upcomingTasks) {
        this.upcomingTasks = upcomingTasks;
    }

    public String getFeeSemester() {
        return feeSemester;
    }

    public void setFeeSemester(String feeSemester) {
        this.feeSemester = feeSemester;
    }

    public String getFeeAmountDue() {
        return feeAmountDue;
    }

    public void setFeeAmountDue(String feeAmountDue) {
        this.feeAmountDue = feeAmountDue;
    }

    public String getFeeDueDate() {
        return feeDueDate;
    }

    public void setFeeDueDate(String feeDueDate) {
        this.feeDueDate = feeDueDate;
    }

    public String getFeeStatus() {
        return feeStatus;
    }

    public void setFeeStatus(String feeStatus) {
        this.feeStatus = feeStatus;
    }

    public DashboardChartDTO getCharts() {
        return charts;
    }

    public void setCharts(DashboardChartDTO charts) {
        this.charts = charts;
    }
}
