package com.sums.university.dto.dashboard;

public class SubjectDTO {
    private String code;
    private String name;
    private int credits;
    private String lecturer;
    private String semester;
    private String enrollmentStatus;
    private Integer progressPercentage; // null if unmeasurable
    private String progressDisplay;
    private String gradeStatus;
    private String badgeColor;
    private boolean demo;

    public SubjectDTO() {}

    public SubjectDTO(String code, String name, int credits, String lecturer, String semester,
                      String enrollmentStatus, Integer progressPercentage, String progressDisplay,
                      String gradeStatus, String badgeColor, boolean demo) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.lecturer = lecturer;
        this.semester = semester;
        this.enrollmentStatus = enrollmentStatus;
        this.progressPercentage = progressPercentage;
        this.progressDisplay = progressDisplay;
        this.gradeStatus = gradeStatus;
        this.badgeColor = badgeColor;
        this.demo = demo;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getLecturer() { return lecturer; }
    public void setLecturer(String lecturer) { this.lecturer = lecturer; }
    public String getLecturerName() { return lecturer; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getEnrollmentStatus() { return enrollmentStatus; }
    public void setEnrollmentStatus(String enrollmentStatus) { this.enrollmentStatus = enrollmentStatus; }

    public Integer getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(Integer progressPercentage) { this.progressPercentage = progressPercentage; }

    public String getProgressDisplay() { return progressDisplay; }
    public void setProgressDisplay(String progressDisplay) { this.progressDisplay = progressDisplay; }

    public String getGradeStatus() { return gradeStatus; }
    public void setGradeStatus(String gradeStatus) { this.gradeStatus = gradeStatus; }

    public String getBadgeColor() { return badgeColor; }
    public void setBadgeColor(String badgeColor) { this.badgeColor = badgeColor; }

    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
}
