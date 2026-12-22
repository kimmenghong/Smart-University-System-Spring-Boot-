package com.sums.university.dto;

public class SubjectProgressDTO {
    private String subjectCode;
    private String subjectName;
    private String lecturer;
    private int progressPercentage;
    private String gradeStatus;
    private String badgeColor; // e.g. "primary", "success", "warning", "info"

    public SubjectProgressDTO() {}

    public SubjectProgressDTO(String subjectCode, String subjectName, String lecturer,
                              int progressPercentage, String gradeStatus, String badgeColor) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.lecturer = lecturer;
        this.progressPercentage = progressPercentage;
        this.gradeStatus = gradeStatus;
        this.badgeColor = badgeColor;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getLecturer() {
        return lecturer;
    }

    public void setLecturer(String lecturer) {
        this.lecturer = lecturer;
    }

    public int getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(int progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public String getGradeStatus() {
        return gradeStatus;
    }

    public void setGradeStatus(String gradeStatus) {
        this.gradeStatus = gradeStatus;
    }

    public String getBadgeColor() {
        return badgeColor;
    }

    public void setBadgeColor(String badgeColor) {
        this.badgeColor = badgeColor;
    }
}
