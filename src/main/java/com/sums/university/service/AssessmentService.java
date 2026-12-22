package com.sums.university.service;

import com.sums.university.dto.examination.AssessmentDTO;
import com.sums.university.dto.examination.AssessmentForm;
import com.sums.university.entity.*;
import com.sums.university.exception.AssessmentValidationException;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.AssessmentScoreRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.EnrollmentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final ClassSectionRepository classSectionRepository;
    private final AssessmentScoreRepository scoreRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssessmentWeightService weightService;
    private final AcademicAuditLogRepository auditLogRepository;

    public AssessmentService(AssessmentRepository assessmentRepository,
                             ClassSectionRepository classSectionRepository,
                             AssessmentScoreRepository scoreRepository,
                             EnrollmentRepository enrollmentRepository,
                             AssessmentWeightService weightService,
                             AcademicAuditLogRepository auditLogRepository) {
        this.assessmentRepository = assessmentRepository;
        this.classSectionRepository = classSectionRepository;
        this.scoreRepository = scoreRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.weightService = weightService;
        this.auditLogRepository = auditLogRepository;
    }

    public Assessment createAssessment(AssessmentForm form, String operatorUsername,
                                       Long requestingUserId, boolean isAdmin) {
        if (form.getClassSectionId() == null) {
            throw new IllegalArgumentException("Class section ID is required.");
        }
        if (form.getTitle() == null || form.getTitle().trim().isBlank()) {
            throw new IllegalArgumentException("Assessment title cannot be blank.");
        }
        if (form.getType() == null) {
            throw new IllegalArgumentException("Assessment type cannot be null.");
        }
        if (form.getMaxScore() == null || form.getMaxScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum score must be strictly positive.");
        }
        if (form.getWeightPercentage() == null || form.getWeightPercentage().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight percentage must be strictly positive.");
        }

        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + form.getClassSectionId()));

        // Lecturer assignment authorization check
        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to create assessments for this class section.");
            }
        }

        // Validate weight distribution does not exceed 100%
        weightService.validateAssessmentWeight(section.getId(), form.getWeightPercentage(), null);

        Assessment assessment = new Assessment(
                section,
                form.getAssessmentCode(),
                form.getTitle().trim(),
                form.getDescription() != null ? form.getDescription().trim() : form.getInstructions(),
                form.getType(),
                form.getMaxScore(),
                form.getWeightPercentage(),
                form.getDueDate(),
                form.getInstructions(),
                operatorUsername != null ? operatorUsername : "SYSTEM"
        );
        assessment.setStatus(form.getStatus() != null ? form.getStatus() : AssessmentStatus.DRAFT);
        assessment.setPublished(form.isPublished());

        Assessment saved = assessmentRepository.save(assessment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_CREATED",
                "Assessment",
                saved.getId(),
                String.format("Created assessment '%s' (%s) with weight %.2f%% for section %s",
                        saved.getTitle(), saved.getType(), saved.getWeightPercentage(), section.getDisplayName()),
                "127.0.0.1"
        ));

        return saved;
    }

    public Assessment updateAssessment(Long assessmentId, AssessmentForm form, String operatorUsername,
                                       Long requestingUserId, boolean isAdmin) {
        Assessment assessment = getAssessmentById(assessmentId);

        // Authorization check
        ClassSection section = assessment.getClassSection();
        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to modify this assessment.");
            }
        }

        // Lifecycle rule: Completed, Cancelled or Archived assessments cannot be modified through normal edit
        if (!assessment.getStatus().isEditable()) {
            throw new AssessmentValidationException("Cannot edit assessment in status: " + assessment.getStatus().getDisplayName());
        }

        if (form.getTitle() == null || form.getTitle().trim().isBlank()) {
            throw new IllegalArgumentException("Assessment title cannot be blank.");
        }
        if (form.getType() == null) {
            throw new IllegalArgumentException("Assessment type cannot be null.");
        }
        if (form.getMaxScore() == null || form.getMaxScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum score must be strictly positive.");
        }
        if (form.getWeightPercentage() == null || form.getWeightPercentage().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight percentage must be strictly positive.");
        }

        // Validate weight distribution excluding current assessment
        weightService.validateAssessmentWeight(section.getId(), form.getWeightPercentage(), assessment.getId());

        assessment.setTitle(form.getTitle().trim());
        assessment.setDescription(form.getDescription() != null ? form.getDescription().trim() : form.getInstructions());
        assessment.setType(form.getType());
        assessment.setMaxScore(form.getMaxScore());
        assessment.setWeightPercentage(form.getWeightPercentage());
        assessment.setDueDate(form.getDueDate());
        assessment.setInstructions(form.getInstructions());
        if (form.getStatus() != null && form.getStatus().isEditable()) {
            assessment.setStatus(form.getStatus());
        }
        assessment.setPublished(form.isPublished());

        Assessment updated = assessmentRepository.save(assessment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_UPDATED",
                "Assessment",
                updated.getId(),
                "Updated assessment ID: " + assessmentId + " ('" + updated.getTitle() + "')",
                "127.0.0.1"
        ));

        return updated;
    }

    public void cancelAssessment(Long assessmentId, String operatorUsername, Long requestingUserId, boolean isAdmin) {
        Assessment assessment = getAssessmentById(assessmentId);
        ClassSection section = assessment.getClassSection();

        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to cancel this assessment.");
            }
        }

        assessment.setStatus(AssessmentStatus.CANCELLED);
        if (assessment.getExaminationSchedule() != null) {
            assessment.getExaminationSchedule().setStatus(ExamScheduleStatus.CANCELLED);
        }
        assessmentRepository.save(assessment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_CANCELLED",
                "Assessment",
                assessmentId,
                "Cancelled assessment ID: " + assessmentId + " and associated exam schedule",
                "127.0.0.1"
        ));
    }

    public void togglePublishStatus(Long assessmentId, boolean published, String operatorUsername,
                                   Long requestingUserId, boolean isAdmin) {
        Assessment assessment = getAssessmentById(assessmentId);
        ClassSection section = assessment.getClassSection();

        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to change publish status for this assessment.");
            }
        }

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

    @Transactional(readOnly = true)
    public Assessment getAssessmentById(Long id) {
        return assessmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public AssessmentDTO getAssessmentDTOById(Long id) {
        Assessment a = getAssessmentById(id);
        AssessmentDTO dto = new AssessmentDTO(a);
        if (a.getClassSection() != null) {
            long enrolled = enrollmentRepository.countByClassSectionIdAndStatus(a.getClassSection().getId(), EnrollmentStatus.ENROLLED);
            long graded = scoreRepository.countByAssessmentId(a.getId());
            dto.setTotalEnrolledStudents(enrolled);
            dto.setTotalGradedStudents(graded);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public List<AssessmentDTO> getAssessmentsForLecturer(Long lecturerId, Long sectionId, AssessmentType type) {
        List<Assessment> list = assessmentRepository.findByLecturerIdFiltered(lecturerId, sectionId, type);
        return list.stream().map(a -> {
            AssessmentDTO dto = new AssessmentDTO(a);
            if (a.getClassSection() != null) {
                dto.setTotalEnrolledStudents(enrollmentRepository.countByClassSectionIdAndStatus(a.getClassSection().getId(), EnrollmentStatus.ENROLLED));
                dto.setTotalGradedStudents(scoreRepository.countByAssessmentId(a.getId()));
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AssessmentDTO> getAdminAssessmentsFiltered(Long courseId, String semester, Long lecturerId,
                                                          AssessmentType type, AssessmentStatus status) {
        List<Assessment> list = assessmentRepository.findAdminAssessmentsFiltered(courseId, semester, lecturerId, type, status);
        return list.stream().map(a -> {
            AssessmentDTO dto = new AssessmentDTO(a);
            if (a.getClassSection() != null) {
                dto.setTotalEnrolledStudents(enrollmentRepository.countByClassSectionIdAndStatus(a.getClassSection().getId(), EnrollmentStatus.ENROLLED));
                dto.setTotalGradedStudents(scoreRepository.countByAssessmentId(a.getId()));
            }
            return dto;
        }).collect(Collectors.toList());
    }
}
