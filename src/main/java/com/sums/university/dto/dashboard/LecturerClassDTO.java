package com.sums.university.dto.dashboard;

import java.util.ArrayList;
import java.util.List;

public class LecturerClassDTO {

    private Long id;
    private String courseCode;
    private String courseName;
    private String sectionCode;
    private String semester;
    private int enrolledCount;
    private int capacity;
    private String scheduleDay;
    private String scheduleTime;
    private String classroom;
    private String department;
    private List<StudentRosterItemDTO> enrolledStudents = new ArrayList<>();

    public static class StudentRosterItemDTO {
        private Long studentId;
        private String studentCode;
        private String fullName;
        private String email;
        private String attendanceStatus;
        private String grade;

        public StudentRosterItemDTO() {}

        public StudentRosterItemDTO(Long studentId, String studentCode, String fullName, String email, String attendanceStatus, String grade) {
            this.studentId = studentId;
            this.studentCode = studentCode;
            this.fullName = fullName;
            this.email = email;
            this.attendanceStatus = attendanceStatus;
            this.grade = grade;
        }

        public Long getStudentId() {
            return studentId;
        }

        public Long getId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getStudentCode() {
            return studentCode;
        }

        public void setStudentCode(String studentCode) {
            this.studentCode = studentCode;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getAttendanceStatus() {
            return attendanceStatus;
        }

        public void setAttendanceStatus(String attendanceStatus) {
            this.attendanceStatus = attendanceStatus;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }
    }

    public LecturerClassDTO() {}

    public LecturerClassDTO(Long id, String courseCode, String courseName, String sectionCode, String semester,
                            int enrolledCount, int capacity, String scheduleDay, String scheduleTime,
                            String classroom, String department) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.sectionCode = sectionCode;
        this.semester = semester;
        this.enrolledCount = enrolledCount;
        this.capacity = capacity;
        this.scheduleDay = scheduleDay;
        this.scheduleTime = scheduleTime;
        this.classroom = classroom;
        this.department = department;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getScheduleDay() {
        return scheduleDay;
    }

    public void setScheduleDay(String scheduleDay) {
        this.scheduleDay = scheduleDay;
    }

    public String getScheduleTime() {
        return scheduleTime;
    }

    public void setScheduleTime(String scheduleTime) {
        this.scheduleTime = scheduleTime;
    }

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public List<StudentRosterItemDTO> getEnrolledStudents() {
        return enrolledStudents;
    }

    public void setEnrolledStudents(List<StudentRosterItemDTO> enrolledStudents) {
        this.enrolledStudents = enrolledStudents;
    }
}
