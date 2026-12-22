package com.sums.university.dto.examination;

import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentScore;
import com.sums.university.entity.AssessmentType;
import com.sums.university.entity.ExaminationSchedule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class StudentExaminationDTO {

    private Long assessmentId;
    private String assessmentCode;
    private String title;
    private AssessmentType type;
    private String typeDisplayName;
    private String typeBadgeClass;
    private BigDecimal maxScore;
    private BigDecimal weightPercentage;
    private String instructions;

    // Course info
    private Long classSectionId;
    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private String semester;
    private String lecturerName;

    // Schedule info
    private Long scheduleId;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String classroom;
    private String examinationMode;
    private String scheduleStatus;
    private boolean hasSchedule;
    private long daysRemaining;

    // Score info (only if published!)
    private boolean resultsPublished;
    private BigDecimal obtainedScore;
    private BigDecimal percentage;
    private String gradeLetter;
    private String feedback;

    public StudentExaminationDTO() {}

    public StudentExaminationDTO(Assessment assessment, ExaminationSchedule schedule,
                                 AssessmentScore score, LocalDate today) {
        if (assessment != null) {
            this.assessmentId = assessment.getId();
            this.assessmentCode = assessment.getAssessmentCode();
            this.title = assessment.getTitle();
            this.type = assessment.getType();
            this.typeDisplayName = assessment.getType() != null ? assessment.getType().getDisplayName() : "Exam";
            this.typeBadgeClass = assessment.getType() != null ? assessment.getType().getBadgeClass() : "badge bg-secondary";
            this.maxScore = assessment.getMaxScore();
            this.weightPercentage = assessment.getWeightPercentage();
            this.instructions = assessment.getInstructions();
            this.resultsPublished = assessment.isResultsPublished();

            if (assessment.getClassSection() != null) {
                this.classSectionId = assessment.getClassSection().getId();
                this.sectionCode = assessment.getClassSection().getSectionCode();
                this.semester = assessment.getClassSection().getSemester();
                if (assessment.getClassSection().getCourse() != null) {
                    this.courseCode = assessment.getClassSection().getCourse().getCode();
                    this.courseTitle = assessment.getClassSection().getCourse().getTitle();
                }
                if (assessment.getClassSection().getLecturer() != null) {
                    this.lecturerName = assessment.getClassSection().getLecturer().getDisplayName();
                }
            }
        }

        if (schedule != null) {
            this.hasSchedule = true;
            this.scheduleId = schedule.getId();
            this.examDate = schedule.getExamDate();
            this.startTime = schedule.getStartTime();
            this.endTime = schedule.getEndTime();
            this.classroom = schedule.getLocationDisplay();
            this.examinationMode = schedule.getExaminationMode() != null
                    ? schedule.getExaminationMode().getDisplayName() : "In-Person";
            this.scheduleStatus = schedule.getStatus() != null ? schedule.getStatus().getDisplayName() : "Scheduled";

            if (schedule.getExamDate() != null && today != null) {
                this.daysRemaining = ChronoUnit.DAYS.between(today, schedule.getExamDate());
            }
        } else {
            this.hasSchedule = false;
        }

        if (score != null && (resultsPublished || score.getPublishedAt() != null)) {
            this.obtainedScore = score.getScore();
            this.percentage = score.getPercentage();
            this.feedback = score.getFeedback();
            this.resultsPublished = true;
            if (this.percentage != null) {
                double p = this.percentage.doubleValue();
                if (p >= 85) this.gradeLetter = "A";
                else if (p >= 80) this.gradeLetter = "B+";
                else if (p >= 70) this.gradeLetter = "B";
                else if (p >= 65) this.gradeLetter = "C+";
                else if (p >= 50) this.gradeLetter = "C";
                else if (p >= 45) this.gradeLetter = "D";
                else this.gradeLetter = "F";
            }
        }
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getAssessmentCode() {
        return assessmentCode;
    }

    public void setAssessmentCode(String assessmentCode) {
        this.assessmentCode = assessmentCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        this.type = type;
    }

    public String getTypeDisplayName() {
        return typeDisplayName;
    }

    public void setTypeDisplayName(String typeDisplayName) {
        this.typeDisplayName = typeDisplayName;
    }

    public String getTypeBadgeClass() {
        return typeBadgeClass;
    }

    public void setTypeBadgeClass(String typeBadgeClass) {
        this.typeBadgeClass = typeBadgeClass;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getWeightPercentage() {
        return weightPercentage;
    }

    public void setWeightPercentage(BigDecimal weightPercentage) {
        this.weightPercentage = weightPercentage;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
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

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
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

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public String getExaminationMode() {
        return examinationMode;
    }

    public void setExaminationMode(String examinationMode) {
        this.examinationMode = examinationMode;
    }

    public String getScheduleStatus() {
        return scheduleStatus;
    }

    public void setScheduleStatus(String scheduleStatus) {
        this.scheduleStatus = scheduleStatus;
    }

    public boolean isHasSchedule() {
        return hasSchedule;
    }

    public void setHasSchedule(boolean hasSchedule) {
        this.hasSchedule = hasSchedule;
    }

    public long getDaysRemaining() {
        return daysRemaining;
    }

    public void setDaysRemaining(long daysRemaining) {
        this.daysRemaining = daysRemaining;
    }

    public boolean isResultsPublished() {
        return resultsPublished;
    }

    public void setResultsPublished(boolean resultsPublished) {
        this.resultsPublished = resultsPublished;
    }

    public BigDecimal getObtainedScore() {
        return obtainedScore;
    }

    public void setObtainedScore(BigDecimal obtainedScore) {
        this.obtainedScore = obtainedScore;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public String getGradeLetter() {
        return gradeLetter;
    }

    public void setGradeLetter(String gradeLetter) {
        this.gradeLetter = gradeLetter;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getTimeRangeFormatted() {
        return (startTime != null ? startTime.toString() : "") + " - " + (endTime != null ? endTime.toString() : "");
    }
}
