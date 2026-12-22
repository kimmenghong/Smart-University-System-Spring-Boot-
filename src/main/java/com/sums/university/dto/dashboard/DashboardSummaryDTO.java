package com.sums.university.dto.dashboard;

import java.util.ArrayList;
import java.util.List;

public class DashboardSummaryDTO {
    // Current Selected Student & List of Available Students for Demo Selector
    private StudentDashboardDTO currentStudent;
    private List<StudentDashboardDTO> availableStudents;

    // Profile Link Status
    private boolean hasProfileLink = true;

    // Greeting & University Time
    private String greeting;
    private String currentTimeString;
    private String welcomeMessage;

    // Real and Honest Stat Cards
    private String todaysClassesDisplay;
    private String attendancePercentageDisplay;
    private String overallGradeDisplay;
    private String classRankDisplay;
    private String gpaDisplay;
    private String cgpa;
    private String semesterGpa;
    private String academicStanding;
    private long totalRegisteredStudents;
    private int enrolledCoursesCount = 0;
    private int pendingHomeworkCount = 0;
    private int upcomingExamsCount = 0;

    // Sub-modules & Widgets
    private List<SubjectDTO> subjects;
    private List<TimetableDTO> timetable;
    private List<HomeworkDTO> homework;
    private List<ExamDTO> exams;
    private List<StudyMaterialDTO> studyMaterials;
    private List<AnnouncementDTO> announcements;
    private List<UpcomingTaskDTO> tasks;
    private List<PublishedGradeItemDTO> recentGrades = new ArrayList<>();

    // Fee Info
    private String feeSemester;
    private String feeAmountDue;
    private String feeDueDate;
    private String feeStatus;

    // Chart Analytics
    private DashboardAnalyticsDTO analytics;

    public static class PublishedGradeItemDTO {
        private String courseCode;
        private String courseName;
        private String semester;
        private Double totalScore;
        private String gradeLetter;
        private Double gradePoints;
        private String remarks;

        public PublishedGradeItemDTO() {}

        public PublishedGradeItemDTO(String courseCode, String courseName, String semester,
                                     Double totalScore, String gradeLetter, Double gradePoints, String remarks) {
            this.courseCode = courseCode;
            this.courseName = courseName;
            this.semester = semester;
            this.totalScore = totalScore;
            this.gradeLetter = gradeLetter;
            this.gradePoints = gradePoints;
            this.remarks = remarks;
        }

        public String getCourseCode() { return courseCode; }
        public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

        public String getCourseName() { return courseName; }
        public void setCourseName(String courseName) { this.courseName = courseName; }

        public String getSemester() { return semester; }
        public void setSemester(String semester) { this.semester = semester; }

        public Double getTotalScore() { return totalScore; }
        public void setTotalScore(Double totalScore) { this.totalScore = totalScore; }

        public String getGradeLetter() { return gradeLetter; }
        public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }

        public Double getGradePoints() { return gradePoints; }
        public void setGradePoints(Double gradePoints) { this.gradePoints = gradePoints; }

        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public DashboardSummaryDTO() {}

    public StudentDashboardDTO getCurrentStudent() { return currentStudent; }
    public void setCurrentStudent(StudentDashboardDTO currentStudent) { this.currentStudent = currentStudent; }

    public List<StudentDashboardDTO> getAvailableStudents() { return availableStudents; }
    public void setAvailableStudents(List<StudentDashboardDTO> availableStudents) { this.availableStudents = availableStudents; }

    public boolean isHasProfileLink() { return hasProfileLink; }
    public void setHasProfileLink(boolean hasProfileLink) { this.hasProfileLink = hasProfileLink; }

    public String getGreeting() { return greeting; }
    public void setGreeting(String greeting) { this.greeting = greeting; }

    public String getCurrentTimeString() { return currentTimeString; }
    public void setCurrentTimeString(String currentTimeString) { this.currentTimeString = currentTimeString; }

    public String getWelcomeMessage() { return welcomeMessage; }
    public void setWelcomeMessage(String welcomeMessage) { this.welcomeMessage = welcomeMessage; }

    public String getTodaysClassesDisplay() { return todaysClassesDisplay; }
    public void setTodaysClassesDisplay(String todaysClassesDisplay) { this.todaysClassesDisplay = todaysClassesDisplay; }

    public String getAttendancePercentageDisplay() { return attendancePercentageDisplay; }
    public void setAttendancePercentageDisplay(String attendancePercentageDisplay) { this.attendancePercentageDisplay = attendancePercentageDisplay; }

    public String getOverallGradeDisplay() { return overallGradeDisplay; }
    public void setOverallGradeDisplay(String overallGradeDisplay) { this.overallGradeDisplay = overallGradeDisplay; }

    public String getClassRankDisplay() { return classRankDisplay; }
    public void setClassRankDisplay(String classRankDisplay) { this.classRankDisplay = classRankDisplay; }

    public String getGpaDisplay() { return gpaDisplay; }
    public void setGpaDisplay(String gpaDisplay) { this.gpaDisplay = gpaDisplay; }

    public String getCgpa() { return cgpa; }
    public void setCgpa(String cgpa) { this.cgpa = cgpa; }

    public String getSemesterGpa() { return semesterGpa; }
    public void setSemesterGpa(String semesterGpa) { this.semesterGpa = semesterGpa; }

    public String getAcademicStanding() { return academicStanding; }
    public void setAcademicStanding(String academicStanding) { this.academicStanding = academicStanding; }

    public long getTotalRegisteredStudents() { return totalRegisteredStudents; }
    public void setTotalRegisteredStudents(long totalRegisteredStudents) { this.totalRegisteredStudents = totalRegisteredStudents; }

    public int getEnrolledCoursesCount() { return enrolledCoursesCount; }
    public void setEnrolledCoursesCount(int enrolledCoursesCount) { this.enrolledCoursesCount = enrolledCoursesCount; }

    public int getPendingHomeworkCount() { return pendingHomeworkCount; }
    public void setPendingHomeworkCount(int pendingHomeworkCount) { this.pendingHomeworkCount = pendingHomeworkCount; }

    public int getUpcomingExamsCount() { return upcomingExamsCount; }
    public void setUpcomingExamsCount(int upcomingExamsCount) { this.upcomingExamsCount = upcomingExamsCount; }

    public List<SubjectDTO> getSubjects() { return subjects; }
    public void setSubjects(List<SubjectDTO> subjects) { this.subjects = subjects; }

    public List<TimetableDTO> getTimetable() { return timetable; }
    public void setTimetable(List<TimetableDTO> timetable) { this.timetable = timetable; }

    public List<HomeworkDTO> getHomework() { return homework; }
    public void setHomework(List<HomeworkDTO> homework) { this.homework = homework; }

    public List<ExamDTO> getExams() { return exams; }
    public void setExams(List<ExamDTO> exams) { this.exams = exams; }

    public List<StudyMaterialDTO> getStudyMaterials() { return studyMaterials; }
    public void setStudyMaterials(List<StudyMaterialDTO> studyMaterials) { this.studyMaterials = studyMaterials; }

    public List<AnnouncementDTO> getAnnouncements() { return announcements; }
    public void setAnnouncements(List<AnnouncementDTO> announcements) { this.announcements = announcements; }

    public List<UpcomingTaskDTO> getTasks() { return tasks; }
    public void setTasks(List<UpcomingTaskDTO> tasks) { this.tasks = tasks; }

    public List<PublishedGradeItemDTO> getRecentGrades() { return recentGrades; }
    public void setRecentGrades(List<PublishedGradeItemDTO> recentGrades) { this.recentGrades = recentGrades; }

    public String getFeeSemester() { return feeSemester; }
    public void setFeeSemester(String feeSemester) { this.feeSemester = feeSemester; }

    public String getFeeAmountDue() { return feeAmountDue; }
    public void setFeeAmountDue(String feeAmountDue) { this.feeAmountDue = feeAmountDue; }

    public String getFeeDueDate() { return feeDueDate; }
    public void setFeeDueDate(String feeDueDate) { this.feeDueDate = feeDueDate; }

    public String getFeeStatus() { return feeStatus; }
    public void setFeeStatus(String feeStatus) { this.feeStatus = feeStatus; }

    public DashboardAnalyticsDTO getAnalytics() { return analytics; }
    public void setAnalytics(DashboardAnalyticsDTO analytics) { this.analytics = analytics; }
}
