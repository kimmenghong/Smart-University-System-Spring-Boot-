package com.sums.university.service;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class GradeApprovalService {

    private final GradePublicationRepository publicationRepository;
    private final ClassSectionRepository classSectionRepository;
    private final AssessmentRepository assessmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssessmentScoreRepository scoreRepository;
    private final GradeCalculationService calculationService;
    private final GradeAuditService auditService;

    public GradeApprovalService(GradePublicationRepository publicationRepository,
                                ClassSectionRepository classSectionRepository,
                                AssessmentRepository assessmentRepository,
                                EnrollmentRepository enrollmentRepository,
                                AssessmentScoreRepository scoreRepository,
                                GradeCalculationService calculationService,
                                GradeAuditService auditService) {
        this.publicationRepository = publicationRepository;
        this.classSectionRepository = classSectionRepository;
        this.assessmentRepository = assessmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.scoreRepository = scoreRepository;
        this.calculationService = calculationService;
        this.auditService = auditService;
    }

    /**
     * Lecturer submits a section's grades for administrative review.
     */
    public GradePublication submitGradebookForReview(Long classSectionId, String operatorUsername) {
        ClassSection section = classSectionRepository.findById(classSectionId)
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + classSectionId));

        GradePublication publication = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(classSectionId)
                .orElseGet(() -> new GradePublication(section, operatorUsername, PublicationStatus.DRAFT));

        if (publication.getStatus() == PublicationStatus.PUBLISHED) {
            throw new IllegalStateException("Gradebook is already published. Use official correction workflow.");
        }
        if (publication.getStatus() == PublicationStatus.SUBMITTED || publication.getStatus() == PublicationStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Gradebook is already submitted and awaiting review.");
        }

        // Validate weight policy: must equal 100.00%
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(classSectionId);
        if (assessments.isEmpty()) {
            throw new IllegalStateException("Cannot submit gradebook: No assessments defined for this section.");
        }
        if (!calculationService.isSectionWeightValid(assessments)) {
            BigDecimal totalWeight = calculationService.calculateTotalAssessmentWeight(assessments);
            throw new IllegalStateException("Cannot submit gradebook: Assessment weights must sum exactly to 100.00% (currently " + totalWeight + "%).");
        }

        // Validate completeness: all enrolled students must have a recorded score for all assessments
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(classSectionId, EnrollmentStatus.ENROLLED);
        if (enrollments.isEmpty()) {
            throw new IllegalStateException("Cannot submit gradebook: No students enrolled in this section.");
        }

        List<AssessmentScore> allScores = scoreRepository.findByAssessmentClassSectionId(classSectionId);
        Map<Long, Map<Long, AssessmentScore>> scoresByStudent = allScores.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getStudent().getId(),
                        Collectors.toMap(s -> s.getAssessment().getId(), s -> s, (s1, s2) -> s1)
                ));

        for (Enrollment e : enrollments) {
            Long studentId = e.getStudent().getId();
            Map<Long, AssessmentScore> studentScores = scoresByStudent.getOrDefault(studentId, Map.of());
            for (Assessment a : assessments) {
                AssessmentScore score = studentScores.get(a.getId());
                if (score == null || score.getScore() == null) {
                    throw new IllegalStateException("Cannot submit gradebook: Student " + e.getStudent().getFullName() +
                            " (" + e.getStudent().getStudentCode() + ") is missing score for '" + a.getTitle() + "'.");
                }
            }
        }

        // Calculate and save course summaries before submission
        calculationService.calculateAndSaveSectionSummaries(section, assessments, enrollments, allScores);

        publication.setStatus(PublicationStatus.SUBMITTED);
        publication.setSubmittedBy(operatorUsername);
        publication.setSubmittedAt(LocalDateTime.now());
        publication.setRejectionReason(null);
        GradePublication saved = publicationRepository.save(publication);

        auditService.logPublicationAction(saved.getId(), classSectionId, "GRADES_SUBMITTED",
                "Submitted for administrative approval", operatorUsername, "127.0.0.1");

        return saved;
    }

    /**
     * Administrator initiates review on a submitted gradebook.
     */
    public GradePublication startReview(Long publicationId, String adminUsername) {
        GradePublication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Grade publication not found with ID: " + publicationId));

        if (publication.getStatus() == PublicationStatus.SUBMITTED) {
            publication.setStatus(PublicationStatus.UNDER_REVIEW);
            publication.setReviewedBy(adminUsername);
            publication.setReviewedAt(LocalDateTime.now());
            publication = publicationRepository.save(publication);

            auditService.logPublicationAction(publication.getId(), publication.getClassSection().getId(),
                    "GRADES_UNDER_REVIEW", "Review initiated by administrator", adminUsername, "127.0.0.1");
        }

        return publication;
    }

    /**
     * Administrator approves the submitted gradebook.
     */
    public GradePublication approveGradebook(Long publicationId, String adminUsername, String remarks) {
        GradePublication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Grade publication not found with ID: " + publicationId));

        if (publication.getStatus() != PublicationStatus.SUBMITTED && publication.getStatus() != PublicationStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only submitted or under-review gradebooks can be approved. Current status: " + publication.getStatus());
        }

        // Verify policy compliance
        Long sectionId = publication.getClassSection().getId();
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(sectionId);
        if (!calculationService.isSectionWeightValid(assessments)) {
            throw new IllegalStateException("Cannot approve gradebook: Assessment weights do not equal 100.00%.");
        }

        publication.setStatus(PublicationStatus.APPROVED);
        publication.setReviewedBy(adminUsername);
        publication.setReviewedAt(LocalDateTime.now());
        if (remarks != null && !remarks.isBlank()) {
            publication.setRemarks(remarks);
        }
        publication.setRejectionReason(null);
        GradePublication saved = publicationRepository.save(publication);

        auditService.logPublicationAction(saved.getId(), sectionId, "GRADES_APPROVED",
                "Approved by administrator. Remarks: " + remarks, adminUsername, "127.0.0.1");

        return saved;
    }

    /**
     * Administrator rejects the submitted gradebook, returning it to the lecturer with feedback.
     */
    public GradePublication rejectGradebook(Long publicationId, String reason, String adminUsername) {
        if (reason == null || reason.trim().length() < 5) {
            throw new IllegalArgumentException("Rejection reason must be at least 5 characters.");
        }

        GradePublication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Grade publication not found with ID: " + publicationId));

        if (publication.getStatus() != PublicationStatus.SUBMITTED &&
            publication.getStatus() != PublicationStatus.UNDER_REVIEW &&
            publication.getStatus() != PublicationStatus.APPROVED) {
            throw new IllegalStateException("Cannot reject gradebook with status: " + publication.getStatus());
        }

        Long sectionId = publication.getClassSection().getId();
        publication.setStatus(PublicationStatus.REJECTED);
        publication.setRejectionReason(reason.trim());
        publication.setReviewedBy(adminUsername);
        publication.setReviewedAt(LocalDateTime.now());
        GradePublication saved = publicationRepository.save(publication);

        auditService.logPublicationAction(saved.getId(), sectionId, "GRADES_REJECTED",
                "Rejected by administrator. Reason: " + reason.trim(), adminUsername, "127.0.0.1");

        return saved;
    }

    /**
     * Administrator officially publishes approved grades to students.
     */
    public GradePublication publishApprovedGradebook(Long publicationId, String adminUsername, String remarks) {
        GradePublication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Grade publication not found with ID: " + publicationId));

        if (publication.getStatus() != PublicationStatus.APPROVED) {
            throw new IllegalStateException("Only approved gradebooks can be published. Current status: " + publication.getStatus());
        }

        Long sectionId = publication.getClassSection().getId();
        publication.setStatus(PublicationStatus.PUBLISHED);
        publication.setPublishedByUsername(adminUsername);
        publication.setPublishedAt(LocalDateTime.now());
        if (remarks != null && !remarks.isBlank()) {
            publication.setRemarks(remarks);
        }
        GradePublication saved = publicationRepository.save(publication);

        // Mark all assessments in this section as published
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(sectionId);
        for (Assessment a : assessments) {
            a.setPublished(true);
            a.setPublicationStatus(ResultPublicationStatus.PUBLISHED);
            assessmentRepository.save(a);
        }

        // Also ensure individual scores have publishedAt timestamp set
        List<AssessmentScore> scores = scoreRepository.findByAssessmentClassSectionId(sectionId);
        for (AssessmentScore s : scores) {
            if (s.getPublishedAt() == null) {
                s.setPublishedAt(LocalDateTime.now());
                scoreRepository.save(s);
            }
        }

        auditService.logPublicationAction(saved.getId(), sectionId, "GRADES_PUBLISHED",
                "Official publication released to students. Remarks: " + remarks, adminUsername, "127.0.0.1");

        return saved;
    }

    /**
     * Invalidates prior approval or submitted state if any scores are edited.
     */
    public void invalidateApprovalIfModified(Long classSectionId, String operatorUsername) {
        Optional<GradePublication> pubOpt = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(classSectionId);
        if (pubOpt.isPresent()) {
            GradePublication pub = pubOpt.get();
            if (pub.getStatus() == PublicationStatus.APPROVED ||
                pub.getStatus() == PublicationStatus.SUBMITTED ||
                pub.getStatus() == PublicationStatus.UNDER_REVIEW) {
                PublicationStatus oldStatus = pub.getStatus();
                pub.setStatus(PublicationStatus.DRAFT);
                publicationRepository.save(pub);

                auditService.logPublicationAction(pub.getId(), classSectionId, "APPROVAL_INVALIDATED",
                        "Gradebook status reset to DRAFT from " + oldStatus + " due to score modification",
                        operatorUsername, "127.0.0.1");
            }
        }
    }
}

