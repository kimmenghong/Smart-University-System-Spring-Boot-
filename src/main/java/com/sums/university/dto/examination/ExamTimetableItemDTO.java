package com.sums.university.dto.examination;

import com.sums.university.entity.AssessmentType;
import com.sums.university.entity.ExaminationSchedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class ExamTimetableItemDTO {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private Long id;
    private Long assessmentId;
    private String title;
    private AssessmentType type;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String timeRangeString;
    private String classroom;
    private String instructions;
    private String status;
    private long daysRemaining;

    public ExamTimetableItemDTO() {}

    public ExamTimetableItemDTO(ExaminationSchedule es, LocalDate today) {
        this.id = es.getId();
        this.examDate = es.getExamDate();
        this.startTime = es.getStartTime();
        this.endTime = es.getEndTime();
        if (this.startTime != null && this.endTime != null) {
            this.timeRangeString = this.startTime.format(TIME_FORMAT) + " - " + this.endTime.format(TIME_FORMAT);
        } else {
            this.timeRangeString = "TBA";
        }
        this.classroom = es.getClassroom();
        this.instructions = es.getSpecialInstructions();
        this.status = es.getStatus() != null ? es.getStatus().name() : "SCHEDULED";

        if (this.examDate != null && today != null) {
            this.daysRemaining = ChronoUnit.DAYS.between(today, this.examDate);
        }

        if (es.getAssessment() != null) {
            this.assessmentId = es.getAssessment().getId();
            this.title = es.getAssessment().getTitle();
            this.type = es.getAssessment().getType();
            if (es.getAssessment().getClassSection() != null) {
                this.sectionCode = es.getAssessment().getClassSection().getSectionCode();
                if (es.getAssessment().getClassSection().getCourse() != null) {
                    this.courseCode = es.getAssessment().getClassSection().getCourse().getCode();
                    this.courseTitle = es.getAssessment().getClassSection().getCourse().getTitle();
                }
            }
        }
    }

    public Long getId() {
        return id;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public String getTitle() {
        return title;
    }

    public AssessmentType getType() {
        return type;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCourseName() {
        return courseTitle;
    }

    public String getAssessmentName() {
        return title;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public LocalDate getExamDate() {
        return examDate;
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

    public String getTimeSlot() {
        return timeRangeString;
    }

    public String getClassroom() {
        return classroom;
    }

    public String getInstructions() {
        return instructions;
    }

    public String getStatus() {
        return status;
    }

    public long getDaysRemaining() {
        return daysRemaining;
    }
}
