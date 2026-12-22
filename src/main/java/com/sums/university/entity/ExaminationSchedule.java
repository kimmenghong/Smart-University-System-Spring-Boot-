package com.sums.university.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "examination_schedules",
    indexes = {
        @Index(name = "idx_exam_sched_assessment", columnList = "assessment_id"),
        @Index(name = "idx_exam_sched_date", columnList = "exam_date, start_time, end_time"),
        @Index(name = "idx_exam_sched_status", columnList = "status"),
        @Index(name = "idx_exam_sched_mode", columnList = "examination_mode")
    }
)
public class ExaminationSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classroom_id")
    private Classroom classroomEntity;

    @Column(length = 80)
    private String classroom;

    @Enumerated(EnumType.STRING)
    @Column(name = "examination_mode", nullable = false, length = 30)
    private ExaminationMode examinationMode = ExaminationMode.IN_PERSON;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExamScheduleStatus status = ExamScheduleStatus.SCHEDULED;

    @Column(columnDefinition = "TEXT")
    private String specialInstructions;

    @Version
    @Column(name = "version")
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public ExaminationSchedule() {}

    public ExaminationSchedule(Assessment assessment, LocalDate examDate, LocalTime startTime,
                               LocalTime endTime, String classroom, String specialInstructions) {
        this.assessment = assessment;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.classroom = classroom;
        this.specialInstructions = specialInstructions;
        this.examinationMode = ExaminationMode.IN_PERSON;
        this.status = ExamScheduleStatus.SCHEDULED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public ExaminationSchedule(Assessment assessment, LocalDate examDate, LocalTime startTime,
                               LocalTime endTime, Classroom classroomEntity, String classroom,
                               ExaminationMode examinationMode, String specialInstructions) {
        this.assessment = assessment;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.classroomEntity = classroomEntity;
        this.classroom = (classroomEntity != null) ? classroomEntity.getFullDisplayName() : classroom;
        this.examinationMode = (examinationMode != null) ? examinationMode : ExaminationMode.IN_PERSON;
        this.specialInstructions = specialInstructions;
        this.status = ExamScheduleStatus.SCHEDULED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
        if (examinationMode == null) {
            examinationMode = ExaminationMode.IN_PERSON;
        }
        if (status == null) {
            status = ExamScheduleStatus.SCHEDULED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Assessment getAssessment() {
        return assessment;
    }

    public void setAssessment(Assessment assessment) {
        this.assessment = assessment;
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

    public Classroom getClassroomEntity() {
        return classroomEntity;
    }

    public void setClassroomEntity(Classroom classroomEntity) {
        this.classroomEntity = classroomEntity;
        if (classroomEntity != null) {
            this.classroom = classroomEntity.getFullDisplayName();
        }
    }

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public ExaminationMode getExaminationMode() {
        return examinationMode;
    }

    public void setExaminationMode(ExaminationMode examinationMode) {
        this.examinationMode = examinationMode;
    }

    public ExamScheduleStatus getStatus() {
        return status;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper display methods
    public String getLocationDisplay() {
        if (examinationMode == ExaminationMode.ONLINE) {
            return "Online / Virtual";
        }
        if (classroom != null && !classroom.isBlank()) {
            return (examinationMode == ExaminationMode.HYBRID) ? classroom + " (Hybrid)" : classroom;
        }
        return "Location TBA";
    }

    public String getTimeRangeFormatted() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("hh:mm a");
        return (startTime != null ? startTime.format(f) : "") + " - " + (endTime != null ? endTime.format(f) : "");
    }

    public boolean isActive() {
        return status != null && status.isActive();
    }
}

