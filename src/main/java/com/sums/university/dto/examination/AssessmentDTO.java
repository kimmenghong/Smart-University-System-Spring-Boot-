package com.sums.university.dto.examination;

import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentStatus;
import com.sums.university.entity.AssessmentType;
import com.sums.university.entity.ResultPublicationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AssessmentDTO {

    private Long id;
    private String assessmentCode;
    private String title;
    private String description;
    private AssessmentType type;
    private String typeDisplayName;
    private String typeBadgeClass;
    private BigDecimal maxScore;
    private BigDecimal weightPercentage;
    private LocalDateTime dueDate;
    private boolean published;
    private AssessmentStatus status;
    private String statusDisplayName;
    private String statusBadgeClass;
    private ResultPublicationStatus publicationStatus;
    private String createdBy;

    // ClassSection & Course metadata
    private Long classSectionId;
    private String sectionCode;
    private String courseCode;
    private String courseTitle;
    private String semester;
    private String academicYear;
    private Long lecturerId;
    private String lecturerName;

    // Examination Schedule if scheduled
    private Long scheduleId;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String classroom;
    private String examinationMode;
    private String scheduleStatus;
    private boolean hasSchedule;

    // Scoring statistics
    private long totalEnrolledStudents;
    private long totalGradedStudents;
    private BigDecimal averageScore;

    public AssessmentDTO() {}

    public AssessmentDTO(Assessment assessment) {
        if (assessment != null) {
            this.id = assessment.getId();
            this.assessmentCode = assessment.getAssessmentCode();
            this.title = assessment.getTitle();
            this.description = assessment.getDescription();
            this.type = assessment.getType();
            this.typeDisplayName = assessment.getType() != null ? assessment.getType().getDisplayName() : "Assessment";
            this.typeBadgeClass = assessment.getType() != null ? assessment.getType().getBadgeClass() : "badge bg-secondary";
            this.maxScore = assessment.getMaxScore();
            this.weightPercentage = assessment.getWeightPercentage();
            this.dueDate = assessment.getDueDate();
            this.published = assessment.isPublished();
            this.status = assessment.getStatus();
            this.statusDisplayName = assessment.getStatus() != null ? assessment.getStatus().getDisplayName() : "Draft";
            this.statusBadgeClass = assessment.getStatus() != null ? assessment.getStatus().getBadgeClass() : "badge bg-secondary";
            this.publicationStatus = assessment.getPublicationStatus();
            this.createdBy = assessment.getCreatedBy();

            if (assessment.getClassSection() != null) {
                this.classSectionId = assessment.getClassSection().getId();
                this.sectionCode = assessment.getClassSection().getSectionCode();
                this.semester = assessment.getClassSection().getSemester();
                this.academicYear = assessment.getClassSection().getAcademicYear();
                if (assessment.getClassSection().getCourse() != null) {
                    this.courseCode = assessment.getClassSection().getCourse().getCode();
                    this.courseTitle = assessment.getClassSection().getCourse().getTitle();
                }
                if (assessment.getClassSection().getLecturer() != null) {
                    this.lecturerId = assessment.getClassSection().getLecturer().getId();
                    this.lecturerName = assessment.getClassSection().getLecturer().getDisplayName();
                }
            }

            if (assessment.getExaminationSchedule() != null) {
                this.hasSchedule = true;
                this.scheduleId = assessment.getExaminationSchedule().getId();
                this.examDate = assessment.getExaminationSchedule().getExamDate();
                this.startTime = assessment.getExaminationSchedule().getStartTime();
                this.endTime = assessment.getExaminationSchedule().getEndTime();
                this.classroom = assessment.getExaminationSchedule().getLocationDisplay();
                this.examinationMode = assessment.getExaminationSchedule().getExaminationMode() != null
                        ? assessment.getExaminationSchedule().getExaminationMode().getDisplayName() : "In-Person";
                this.scheduleStatus = assessment.getExaminationSchedule().getStatus() != null
                        ? assessment.getExaminationSchedule().getStatus().getDisplayName() : "Scheduled";
            } else {
                this.hasSchedule = false;
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public AssessmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssessmentStatus status) {
        this.status = status;
    }

    public String getStatusDisplayName() {
        return statusDisplayName;
    }

    public void setStatusDisplayName(String statusDisplayName) {
        this.statusDisplayName = statusDisplayName;
    }

    public String getStatusBadgeClass() {
        return statusBadgeClass;
    }

    public void setStatusBadgeClass(String statusBadgeClass) {
        this.statusBadgeClass = statusBadgeClass;
    }

    public ResultPublicationStatus getPublicationStatus() {
        return publicationStatus;
    }

    public void setPublicationStatus(ResultPublicationStatus publicationStatus) {
        this.publicationStatus = publicationStatus;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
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

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Long getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Long lecturerId) {
        this.lecturerId = lecturerId;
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

    public long getTotalEnrolledStudents() {
        return totalEnrolledStudents;
    }

    public void setTotalEnrolledStudents(long totalEnrolledStudents) {
        this.totalEnrolledStudents = totalEnrolledStudents;
    }

    public long getTotalGradedStudents() {
        return totalGradedStudents;
    }

    public void setTotalGradedStudents(long totalGradedStudents) {
        this.totalGradedStudents = totalGradedStudents;
    }

    public BigDecimal getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(BigDecimal averageScore) {
        this.averageScore = averageScore;
    }

    public String getFormattedScheduleTime() {
        if (startTime != null && endTime != null) {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("hh:mm a");
            return startTime.format(f) + " - " + endTime.format(f);
        }
        return "TBA";
    }

    public String getFormattedExamDate() {
        if (examDate != null) {
            return examDate.format(DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy"));
        }
        return "Not Scheduled";
    }
}
