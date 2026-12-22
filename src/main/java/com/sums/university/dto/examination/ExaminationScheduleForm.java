package com.sums.university.dto.examination;

import com.sums.university.entity.ExamScheduleStatus;
import com.sums.university.entity.ExaminationMode;
import com.sums.university.entity.ExaminationSchedule;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

public class ExaminationScheduleForm {

    private Long id;

    @NotNull(message = "Assessment is required")
    private Long assessmentId;

    @NotNull(message = "Examination date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate examDate;

    @NotNull(message = "Start time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime endTime;

    private Long classroomId;

    private String classroom;

    private ExaminationMode examinationMode = ExaminationMode.IN_PERSON;

    private ExamScheduleStatus status = ExamScheduleStatus.SCHEDULED;

    private String specialInstructions;

    public ExaminationScheduleForm() {}

    public ExaminationScheduleForm(ExaminationSchedule schedule) {
        if (schedule != null) {
            this.id = schedule.getId();
            this.assessmentId = schedule.getAssessment() != null ? schedule.getAssessment().getId() : null;
            this.examDate = schedule.getExamDate();
            this.startTime = schedule.getStartTime();
            this.endTime = schedule.getEndTime();
            this.classroomId = schedule.getClassroomEntity() != null ? schedule.getClassroomEntity().getId() : null;
            this.classroom = schedule.getClassroom();
            this.examinationMode = schedule.getExaminationMode();
            this.status = schedule.getStatus();
            this.specialInstructions = schedule.getSpecialInstructions();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Long getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Long classroomId) {
        this.classroomId = classroomId;
    }

    public String getClassroom() {
        if ((classroom == null || classroom.isBlank()) && examinationMode == ExaminationMode.ONLINE) {
            return "Online / Virtual";
        }
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public ExaminationMode getExaminationMode() {
        return examinationMode != null ? examinationMode : ExaminationMode.IN_PERSON;
    }

    public void setExaminationMode(ExaminationMode examinationMode) {
        this.examinationMode = examinationMode;
    }

    public ExamScheduleStatus getStatus() {
        return status != null ? status : ExamScheduleStatus.SCHEDULED;
    }

    public void setStatus(ExamScheduleStatus status) {
        this.status = status;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
}

