package com.sums.university.dto.assignments;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentDeadlineState;

import java.time.format.DateTimeFormatter;

public class AssignmentCalendarEventDTO {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    private Long id;
    private String title;
    private String start;
    private String end;
    private String timeDisplay;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private String deadlineState;
    private String badgeClass;
    private String url;
    private String color;
    private boolean submitted;
    private boolean allDay = false;

    public AssignmentCalendarEventDTO() {}

    public AssignmentCalendarEventDTO(Assignment a, AssignmentDeadlineState state, boolean submitted, String color) {
        if (a != null) {
            this.id = a.getId();
            this.title = a.getTitle();
            this.start = a.getDueAt() != null ? a.getDueAt().format(ISO_FORMATTER) : null;
            this.end = a.getClosingAt() != null ? a.getClosingAt().format(ISO_FORMATTER) : this.start;
            this.timeDisplay = a.getDueAt() != null ? a.getDueAt().format(DISPLAY_FORMATTER) : "";
            this.deadlineState = state != null ? state.name() : "OPEN";
            this.badgeClass = state != null ? state.getBadgeClass() : "badge bg-secondary";
            this.url = "/student/assignments/" + a.getId();
            this.submitted = submitted;
            this.color = color != null ? color : "#0d6efd";

            if (a.getClassSection() != null) {
                this.sectionCode = a.getClassSection().getSectionCode();
                if (a.getClassSection().getCourse() != null) {
                    this.courseCode = a.getClassSection().getCourse().getCourseCode();
                    this.courseTitle = a.getClassSection().getCourse().getTitle();
                }
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public String getTimeDisplay() {
        return timeDisplay;
    }

    public void setTimeDisplay(String timeDisplay) {
        this.timeDisplay = timeDisplay;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getDeadlineState() {
        return deadlineState;
    }

    public void setDeadlineState(String deadlineState) {
        this.deadlineState = deadlineState;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public void setBadgeClass(String badgeClass) {
        this.badgeClass = badgeClass;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public void setSubmitted(boolean submitted) {
        this.submitted = submitted;
    }

    public boolean isAllDay() {
        return allDay;
    }

    public void setAllDay(boolean allDay) {
        this.allDay = allDay;
    }
}

