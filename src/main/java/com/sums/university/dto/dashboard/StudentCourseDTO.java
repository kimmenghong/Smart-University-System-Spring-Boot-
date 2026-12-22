package com.sums.university.dto.dashboard;

public class StudentCourseDTO {

    private String courseCode;
    private String courseName;
    private int credits;
    private String lecturerName;
    private String semester;
    private String enrollmentStatus;
    private String grade;
    private String schedule;
    private String room;

    public StudentCourseDTO() {}

    public StudentCourseDTO(String courseCode, String courseName, int credits, String lecturerName,
                            String semester, String enrollmentStatus, String grade, String schedule, String room) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credits = credits;
        this.lecturerName = lecturerName;
        this.semester = semester;
        this.enrollmentStatus = enrollmentStatus;
        this.grade = grade;
        this.schedule = schedule;
        this.room = room;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }

    public void setEnrollmentStatus(String enrollmentStatus) {
        this.enrollmentStatus = enrollmentStatus;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }
}
