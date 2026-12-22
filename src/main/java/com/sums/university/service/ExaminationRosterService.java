package com.sums.university.service;

import com.sums.university.dto.examination.ExaminationRosterDTO;
import com.sums.university.entity.*;
import com.sums.university.exception.AssessmentValidationException;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.AssessmentScoreRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.StudentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExaminationRosterService {

    private final AssessmentRepository assessmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssessmentScoreRepository scoreRepository;
    private final StudentRepository studentRepository;
    private final AcademicAuditLogRepository auditLogRepository;

    public ExaminationRosterService(AssessmentRepository assessmentRepository,
                                  EnrollmentRepository enrollmentRepository,
                                  AssessmentScoreRepository scoreRepository,
                                  StudentRepository studentRepository,
                                  AcademicAuditLogRepository auditLogRepository) {
        this.assessmentRepository = assessmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.scoreRepository = scoreRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Loads the examination roster and scoring records for the specified assessment.
     * Enforces lecturer ownership unless requesting user is administrator.
     */
    @Transactional(readOnly = true)
    public ExaminationRosterDTO getExaminationRoster(Long assessmentId, Long requestingUserId, boolean isAdmin) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        ClassSection section = assessment.getClassSection();
        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to view or manage the examination roster for this class section.");
            }
        }

        ExaminationRosterDTO rosterDTO = new ExaminationRosterDTO();
        rosterDTO.setAssessmentId(assessment.getId());
        rosterDTO.setAssessmentCode(assessment.getAssessmentCode());
        rosterDTO.setAssessmentTitle(assessment.getTitle());
        rosterDTO.setAssessmentType(assessment.getType() != null ? assessment.getType().getDisplayName() : "Assessment");
        rosterDTO.setMaxScore(assessment.getMaxScore());
        rosterDTO.setWeightPercentage(assessment.getWeightPercentage());
        rosterDTO.setClassSectionId(section.getId());
        rosterDTO.setSectionName(section.getDisplayName());
        rosterDTO.setCourseName(section.getCourseName());
        rosterDTO.setLecturerName(section.getLecturer() != null ? section.getLecturer().getDisplayName() : "Unassigned");

        // 1. Fetch real active enrolled students
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(section.getId(), EnrollmentStatus.ENROLLED);

        // 2. Fetch existing scores for this assessment
        List<AssessmentScore> scores = scoreRepository.findByAssessmentId(assessmentId);
        Map<Long, AssessmentScore> scoreMap = scores.stream()
                .collect(Collectors.toMap(s -> s.getStudent().getId(), s -> s, (s1, s2) -> s1));

        List<ExaminationRosterDTO.RosterStudentItem> items = new ArrayList<>();
        BigDecimal sumScores = BigDecimal.ZERO;
        BigDecimal highest = BigDecimal.ZERO;
        BigDecimal lowest = null;
        long gradedCount = 0;

        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            AssessmentScore score = scoreMap.get(student.getId());

            ExaminationRosterDTO.RosterStudentItem item = new ExaminationRosterDTO.RosterStudentItem(
                    student, score, assessment.isResultsPublished());
            items.add(item);

            if (score != null && score.getScore() != null) {
                gradedCount++;
                BigDecimal val = score.getScore();
                sumScores = sumScores.add(val);
                if (val.compareTo(highest) > 0) {
                    highest = val;
                }
                if (lowest == null || val.compareTo(lowest) < 0) {
                    lowest = val;
                }
            }
        }

        rosterDTO.setStudents(items);
        rosterDTO.setTotalEnrolled(enrollments.size());
        rosterDTO.setTotalGraded(gradedCount);
        rosterDTO.setHighestScore(highest);
        rosterDTO.setLowestScore(lowest != null ? lowest : BigDecimal.ZERO);
        if (gradedCount > 0) {
            rosterDTO.setAverageScore(sumScores.divide(BigDecimal.valueOf(gradedCount), 2, RoundingMode.HALF_UP));
        } else {
            rosterDTO.setAverageScore(BigDecimal.ZERO);
        }

        return rosterDTO;
    }

    /**
     * Records or updates a student's score for an assessment.
     */
    public AssessmentScore recordScore(Long assessmentId, Long studentId, BigDecimal score,
                                       String feedback, String operatorUsername,
                                       Long requestingUserId, boolean isAdmin) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        ClassSection section = assessment.getClassSection();
        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to record scores for this class section.");
            }
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        // Validate score boundaries
        if (score != null) {
            if (score.compareTo(BigDecimal.ZERO) < 0) {
                throw new AssessmentValidationException("Score cannot be negative.");
            }
            if (assessment.getMaxScore() != null && score.compareTo(assessment.getMaxScore()) > 0) {
                throw new AssessmentValidationException(String.format(
                        "Score (%.2f) cannot exceed the maximum score (%.2f) for this assessment.",
                        score, assessment.getMaxScore()
                ));
            }
        }

        AssessmentScore scoreEntity = scoreRepository.findByAssessmentIdAndStudentId(assessmentId, studentId)
                .orElse(null);

        if (scoreEntity == null) {
            scoreEntity = new AssessmentScore(assessment, student, score, operatorUsername, feedback);
        } else {
            scoreEntity.setScore(score);
            scoreEntity.setFeedback(feedback);
            scoreEntity.setGradedBy(operatorUsername);
            scoreEntity.setGradedAt(LocalDateTime.now());
        }

        if (assessment.isResultsPublished()) {
            scoreEntity.setPublishedAt(LocalDateTime.now());
        }

        AssessmentScore saved = scoreRepository.save(scoreEntity);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_SCORE_RECORDED",
                "AssessmentScore",
                saved.getId(),
                String.format("Recorded score %.2f for student %s on assessment '%s'",
                        score != null ? score : BigDecimal.ZERO, student.getStudentCode(), assessment.getTitle()),
                "127.0.0.1"
        ));

        return saved;
    }

    /**
     * Publishes all results for the assessment, making scores visible to students.
     */
    public void publishAssessmentResults(Long assessmentId, boolean publish, String operatorUsername,
                                         Long requestingUserId, boolean isAdmin) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        ClassSection section = assessment.getClassSection();
        if (!isAdmin && requestingUserId != null) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to publish results for this class section.");
            }
        }

        assessment.setPublicationStatus(publish ? ResultPublicationStatus.PUBLISHED : ResultPublicationStatus.UNPUBLISHED);
        assessmentRepository.save(assessment);

        List<AssessmentScore> scores = scoreRepository.findByAssessmentId(assessmentId);
        LocalDateTime now = publish ? LocalDateTime.now() : null;
        for (AssessmentScore s : scores) {
            s.setPublishedAt(now);
            scoreRepository.save(s);
        }

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                publish ? "RESULTS_PUBLISHED" : "RESULTS_UNPUBLISHED",
                "Assessment",
                assessmentId,
                String.format("%s results for assessment '%s'", publish ? "Published" : "Unpublished", assessment.getTitle()),
                "127.0.0.1"
        ));
    }
}
