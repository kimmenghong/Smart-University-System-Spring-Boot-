package com.sums.university.service;

import com.sums.university.dto.examination.AssessmentForm;
import com.sums.university.dto.examination.ExamTimetableItemDTO;
import com.sums.university.dto.examination.ExaminationScheduleForm;
import com.sums.university.dto.examination.StudentExaminationDTO;
import com.sums.university.entity.*;
import com.sums.university.exception.ExaminationConflictException;
import com.sums.university.exception.ExaminationNotFoundException;
import com.sums.university.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExaminationService {

    public static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");

    private final AssessmentRepository assessmentRepository;
    private final ExaminationScheduleRepository scheduleRepository;
    private final ClassSectionRepository classSectionRepository;
    private final AcademicAuditLogRepository auditLogRepository;

    @Autowired(required = false)
    private AssessmentWeightService weightService;

    @Autowired(required = false)
    private ExaminationConflictService conflictService;

    @Autowired(required = false)
    private ClassroomRepository classroomRepository;

    @Autowired(required = false)
    private AssessmentScoreRepository scoreRepository;

    public ExaminationService(AssessmentRepository assessmentRepository,
                              ExaminationScheduleRepository scheduleRepository,
                              ClassSectionRepository classSectionRepository,
                              AcademicAuditLogRepository auditLogRepository) {
        this.assessmentRepository = assessmentRepository;
        this.scheduleRepository = scheduleRepository;
        this.classSectionRepository = classSectionRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public Assessment createAssessment(AssessmentForm form, String operatorUsername) {
        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + form.getClassSectionId()));

        if (form.getMaxScore() == null || form.getMaxScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum score must be strictly positive.");
        }
        if (form.getWeightPercentage() == null || form.getWeightPercentage().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight percentage must be strictly positive.");
        }

        if (weightService != null) {
            weightService.validateAssessmentWeight(section.getId(), form.getWeightPercentage(), null);
        }

        Assessment assessment = new Assessment(
                section,
                form.getTitle().trim(),
                form.getType(),
                form.getMaxScore(),
                form.getWeightPercentage(),
                form.getDueDate(),
                form.getInstructions()
        );
        if (form.getAssessmentCode() != null && !form.getAssessmentCode().isBlank()) {
            assessment.setAssessmentCode(form.getAssessmentCode().trim());
        }
        if (form.getDescription() != null && !form.getDescription().isBlank()) {
            assessment.setDescription(form.getDescription().trim());
        }
        assessment.setStatus(form.getStatus() != null ? form.getStatus() : AssessmentStatus.DRAFT);
        assessment.setPublished(form.isPublished());
        assessment.setCreatedBy(operatorUsername);

        Assessment saved = assessmentRepository.save(assessment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_CREATED",
                "Assessment",
                saved.getId(),
                "Created assessment '" + saved.getTitle() + "' (" + saved.getType() + ") for section " + section.getDisplayName(),
                "127.0.0.1"
        ));

        return saved;
    }

    public Assessment updateAssessment(Long assessmentId, AssessmentForm form, String operatorUsername) {
        Assessment assessment = getAssessmentById(assessmentId);

        if (form.getMaxScore() == null || form.getMaxScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum score must be strictly positive.");
        }
        if (form.getWeightPercentage() == null || form.getWeightPercentage().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight percentage must be strictly positive.");
        }

        if (weightService != null) {
            weightService.validateAssessmentWeight(assessment.getClassSection().getId(), form.getWeightPercentage(), assessmentId);
        }

        assessment.setTitle(form.getTitle().trim());
        assessment.setType(form.getType());
        assessment.setMaxScore(form.getMaxScore());
        assessment.setWeightPercentage(form.getWeightPercentage());
        assessment.setDueDate(form.getDueDate());
        assessment.setInstructions(form.getInstructions());
        if (form.getDescription() != null) {
            assessment.setDescription(form.getDescription().trim());
        }
        if (form.getStatus() != null) {
            assessment.setStatus(form.getStatus());
        }
        assessment.setPublished(form.isPublished());

        Assessment updated = assessmentRepository.save(assessment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_UPDATED",
                "Assessment",
                updated.getId(),
                "Updated assessment ID: " + assessmentId,
                "127.0.0.1"
        ));

        return updated;
    }

    public void togglePublishStatus(Long assessmentId, boolean published, String operatorUsername) {
        Assessment assessment = getAssessmentById(assessmentId);
        assessment.setPublished(published);
        assessment.setPublicationStatus(published ? ResultPublicationStatus.PUBLISHED : ResultPublicationStatus.UNPUBLISHED);
        assessmentRepository.save(assessment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_PUBLISH_TOGGLED",
                "Assessment",
                assessmentId,
                "Toggled publish status to " + published + " for assessment ID: " + assessmentId,
                "127.0.0.1"
        ));
    }

    public ExaminationSchedule scheduleExamination(ExaminationScheduleForm form, String operatorUsername) {
        Assessment assessment = getAssessmentById(form.getAssessmentId());

        validateExamTimes(form.getStartTime(), form.getEndTime());

        // Validate conflicts
        if (conflictService != null) {
            conflictService.validateNoConflicts(
                    form.getAssessmentId(),
                    form.getExamDate(),
                    form.getStartTime(),
                    form.getEndTime(),
                    form.getClassroom(),
                    form.getExaminationMode(),
                    null
            );
        } else {
            validateRoomConflict(form.getClassroom(), form.getExamDate(), form.getStartTime(), form.getEndTime(), null);
        }

        Classroom cr = null;
        if (classroomRepository != null && form.getClassroomId() != null) {
            cr = classroomRepository.findById(form.getClassroomId()).orElse(null);
        }

        ExaminationSchedule schedule = new ExaminationSchedule(
                assessment,
                form.getExamDate(),
                form.getStartTime(),
                form.getEndTime(),
                cr,
                form.getClassroom() != null ? form.getClassroom().trim() : (cr != null ? cr.getFullDisplayName() : "TBA"),
                form.getExaminationMode() != null ? form.getExaminationMode() : ExaminationMode.IN_PERSON,
                form.getSpecialInstructions()
        );
        schedule.setStatus(form.getStatus() != null ? form.getStatus() : ExamScheduleStatus.SCHEDULED);

        ExaminationSchedule saved = scheduleRepository.save(schedule);

        // Update assessment status to SCHEDULED if currently DRAFT
        if (assessment.isDraft()) {
            assessment.setStatus(AssessmentStatus.SCHEDULED);
            assessmentRepository.save(assessment);
        }

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "EXAMINATION_SCHEDULED",
                "ExaminationSchedule",
                saved.getId(),
                "Scheduled exam for assessment '" + assessment.getTitle() + "' on " + form.getExamDate() + " at " + schedule.getLocationDisplay(),
                "127.0.0.1"
        ));

        return saved;
    }

    public ExaminationSchedule updateExaminationSchedule(Long scheduleId, ExaminationScheduleForm form, String operatorUsername) {
        ExaminationSchedule schedule = getScheduleById(scheduleId);

        validateExamTimes(form.getStartTime(), form.getEndTime());

        if (conflictService != null) {
            conflictService.validateNoConflicts(
                    schedule.getAssessment().getId(),
                    form.getExamDate(),
                    form.getStartTime(),
                    form.getEndTime(),
                    form.getClassroom(),
                    form.getExaminationMode(),
                    scheduleId
            );
        } else {
            validateRoomConflict(form.getClassroom(), form.getExamDate(), form.getStartTime(), form.getEndTime(), scheduleId);
        }

        Classroom cr = null;
        if (classroomRepository != null && form.getClassroomId() != null) {
            cr = classroomRepository.findById(form.getClassroomId()).orElse(null);
        }

        schedule.setExamDate(form.getExamDate());
        schedule.setStartTime(form.getStartTime());
        schedule.setEndTime(form.getEndTime());
        if (cr != null) {
            schedule.setClassroomEntity(cr);
        } else if (form.getClassroom() != null) {
            schedule.setClassroom(form.getClassroom().trim());
        }
        if (form.getExaminationMode() != null) {
            schedule.setExaminationMode(form.getExaminationMode());
        }
        if (form.getStatus() != null) {
            schedule.setStatus(form.getStatus());
        }
        schedule.setSpecialInstructions(form.getSpecialInstructions());

        ExaminationSchedule updated = scheduleRepository.save(schedule);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "EXAMINATION_SCHEDULE_UPDATED",
                "ExaminationSchedule",
                updated.getId(),
                "Updated examination schedule ID: " + scheduleId,
                "127.0.0.1"
        ));

        return updated;
    }

    public void cancelExaminationSchedule(Long scheduleId, String operatorUsername) {
        ExaminationSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(ExamScheduleStatus.CANCELLED);
        scheduleRepository.save(schedule);

        if (schedule.getAssessment() != null) {
            schedule.getAssessment().setStatus(AssessmentStatus.CANCELLED);
            assessmentRepository.save(schedule.getAssessment());
        }

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "EXAMINATION_SCHEDULE_CANCELLED",
                "ExaminationSchedule",
                scheduleId,
                "Cancelled examination schedule ID: " + scheduleId,
                "127.0.0.1"
        ));
    }

    @Transactional(readOnly = true)
    public Assessment getAssessmentById(Long id) {
        return assessmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public ExaminationSchedule getScheduleById(Long id) {
        return scheduleRepository.findByIdWithDetails(id)
                .or(() -> scheduleRepository.findById(id))
                .orElseThrow(() -> new ExaminationNotFoundException("Examination schedule not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Assessment> getSectionAssessments(Long classSectionId) {
        return assessmentRepository.findByClassSectionIdOrderByDueDateAsc(classSectionId);
    }

    @Transactional(readOnly = true)
    public List<ExamTimetableItemDTO> getAllUpcomingExams() {
        LocalDate today = LocalDate.now(UNIVERSITY_ZONE);
        return scheduleRepository.findAllUpcomingWithDetails().stream()
                .map(es -> new ExamTimetableItemDTO(es, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ExamTimetableItemDTO> getStudentExamTimetable(Long studentId) {
        LocalDate today = LocalDate.now(UNIVERSITY_ZONE);
        return scheduleRepository.findStudentExamTimetable(studentId).stream()
                .filter(es -> es.getAssessment().isPublished()) // Only published examinations visible to students!
                .map(es -> new ExamTimetableItemDTO(es, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentExaminationDTO> getStudentExaminations(Long studentId) {
        LocalDate today = LocalDate.now(UNIVERSITY_ZONE);
        List<ExaminationSchedule> schedules = scheduleRepository.findStudentExamTimetable(studentId);

        List<StudentExaminationDTO> result = new ArrayList<>();
        for (ExaminationSchedule es : schedules) {
            if (es.getAssessment() != null && es.getAssessment().isPublished()) {
                AssessmentScore score = (scoreRepository != null)
                        ? scoreRepository.findByAssessmentIdAndStudentId(es.getAssessment().getId(), studentId).orElse(null)
                        : null;
                result.add(new StudentExaminationDTO(es.getAssessment(), es, score, today));
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ExamTimetableItemDTO> getLecturerExamTimetable(Long lecturerId) {
        LocalDate today = LocalDate.now(UNIVERSITY_ZONE);
        return scheduleRepository.findLecturerExamTimetable(lecturerId).stream()
                .map(es -> new ExamTimetableItemDTO(es, today))
                .collect(Collectors.toList());
    }

    public void validateExamTimes(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Examination start and end times must be specified.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Examination start time (" + startTime + ") must be before end time (" + endTime + ").");
        }
    }

    public void validateRoomConflict(String classroom, LocalDate examDate,
                                     LocalTime startTime, LocalTime endTime, Long excludeId) {
        if (classroom == null || classroom.trim().isBlank()) {
            return;
        }
        List<ExaminationSchedule> conflicts = scheduleRepository.findRoomConflicts(
                classroom.trim(), examDate, startTime, endTime, excludeId);
        if (!conflicts.isEmpty()) {
            ExaminationSchedule conflict = conflicts.get(0);
            throw new IllegalStateException("Classroom conflict: Examination hall '" + classroom + "' is already reserved by " +
                    conflict.getAssessment().getTitle() + " on " + examDate + " (" +
                    conflict.getStartTime() + " - " + conflict.getEndTime() + ").");
        }
    }

    // Setter helpers for testing injection
    public void setWeightService(AssessmentWeightService weightService) {
        this.weightService = weightService;
    }

    public void setConflictService(ExaminationConflictService conflictService) {
        this.conflictService = conflictService;
    }

    public void setClassroomRepository(ClassroomRepository classroomRepository) {
        this.classroomRepository = classroomRepository;
    }

    public void setScoreRepository(AssessmentScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }
}
