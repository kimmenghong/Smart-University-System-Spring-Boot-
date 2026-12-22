package com.sums.university.dto.timetable;

import com.sums.university.entity.ClassSchedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TimetableSlotDTO {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private Long id;
    private Long sectionId;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private String lecturerName;
    private String classroom;
    private DayOfWeek dayOfWeek;
    private String dayName;
    private LocalTime startTime;
    private LocalTime endTime;
    private String timeRangeString;
    private String status;
    private String colorClass;
    private boolean isToday;
    private String semester;
    private String buildingName;

    public TimetableSlotDTO() {}

    public TimetableSlotDTO(ClassSchedule schedule, DayOfWeek todayDayOfWeek) {
        this.id = schedule.getId();
        if (schedule.getClassSection() != null) {
            this.sectionId = schedule.getClassSection().getId();
            this.sectionCode = schedule.getClassSection().getSectionCode();
            this.semester = schedule.getClassSection().getSemester();
            if (schedule.getClassSection().getCourse() != null) {
                this.courseCode = schedule.getClassSection().getCourse().getCode();
                this.courseTitle = schedule.getClassSection().getCourse().getTitle();
            }
            if (schedule.getClassSection().getLecturer() != null) {
                this.lecturerName = schedule.getClassSection().getLecturer().getDisplayName();
            } else {
                this.lecturerName = "Unassigned";
            }
        }
        this.classroom = schedule.getClassroomDisplayName();
        if (schedule.getClassroomEntity() != null) {
            this.buildingName = schedule.getClassroomEntity().getBuildingName();
        }
        this.dayOfWeek = schedule.getDayOfWeek();
        this.dayName = schedule.getDayOfWeek() != null ? schedule.getDayOfWeek().name() : "";
        this.startTime = schedule.getStartTime();
        this.endTime = schedule.getEndTime();
        if (this.startTime != null && this.endTime != null) {
            this.timeRangeString = this.startTime.format(TIME_FORMAT) + " - " + this.endTime.format(TIME_FORMAT);
        } else {
            this.timeRangeString = "TBA";
        }
        this.status = schedule.getStatus() != null ? schedule.getStatus().name() : "ACTIVE";
        this.isToday = schedule.getDayOfWeek() != null && schedule.getDayOfWeek().equals(todayDayOfWeek);

        // Assign curated color class based on course code
        if (this.courseCode != null) {
            switch (this.courseCode.toUpperCase()) {
                case "CS304":
                    this.colorClass = "primary";
                    break;
                case "CS301":
                    this.colorClass = "success";
                    break;
                case "CS308":
                    this.colorClass = "info";
                    break;
                case "CS312":
                    this.colorClass = "warning";
                    break;
                default:
                    this.colorClass = "secondary";
                    break;
            }
        } else {
            this.colorClass = "primary";
        }
    }

    public Long getId() {
        return id;
    }

    public Long getSectionId() {
        return sectionId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public String getClassroom() {
        return classroom;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public String getDayName() {
        return dayName;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getTimeRangeString() {
        return timeRangeString;
    }

    public String getStatus() {
        return status;
    }

    public String getColorClass() {
        return colorClass;
    }

    public boolean isToday() {
        return isToday;
    }

    public String getSemester() {
        return semester;
    }

    public String getBuildingName() {
        return buildingName;
    }
}
