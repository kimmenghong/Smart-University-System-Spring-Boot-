package com.sums.university.dto.dashboard;

public class TimetableItemDTO {

    private String subjectCode;
    private String subjectName;
    private String sectionCode;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private String room;
    private String lecturer;
    private String type; // "Lecture", "Lab", "Tutorial"

    public TimetableItemDTO() {}

    public TimetableItemDTO(String subjectCode, String subjectName, String sectionCode, String dayOfWeek,
                            String startTime, String endTime, String room, String lecturer, String type) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.sectionCode = sectionCode;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.lecturer = lecturer;
        this.type = type;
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

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getLecturer() {
        return lecturer;
    }

    public void setLecturer(String lecturer) {
        this.lecturer = lecturer;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
