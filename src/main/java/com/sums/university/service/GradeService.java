package com.sums.university.service;

import com.sums.university.dto.grades.*;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GradeService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentScoreRepository scoreRepository;
    private final ClassSectionRepository classSectionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final GradePublicationRepository publicationRepository;
    private final AcademicAuditLogRepository auditLogRepository;
    private final CourseGradeSummaryRepository summaryRepository;
    private final GradeCalculationService calculationService;
    private final GradeAuditService gradeAuditService;
    private final GradeApprovalService gradeApprovalService;

    public GradeService(AssessmentRepository assessmentRepository,
                        AssessmentScoreRepository scoreRepository,
                        ClassSectionRepository classSectionRepository,
                        EnrollmentRepository enrollmentRepository,
                        StudentRepository studentRepository,
                        GradePublicationRepository publicationRepository,
                        AcademicAuditLogRepository auditLogRepository,
                        GradeCalculationService calculationService) {
        this(assessmentRepository, scoreRepository, classSectionRepository, enrollmentRepository,
             studentRepository, publicationRepository, auditLogRepository, null, calculationService, null, null);
    }

    @org.springframework.beans.factory.annotation.Autowired
    public GradeService(AssessmentRepository assessmentRepository,
                        AssessmentScoreRepository scoreRepository,
                        ClassSectionRepository classSectionRepository,
                        EnrollmentRepository enrollmentRepository,
                        StudentRepository studentRepository,
                        GradePublicationRepository publicationRepository,
                        AcademicAuditLogRepository auditLogRepository,
                        CourseGradeSummaryRepository summaryRepository,
                        GradeCalculationService calculationService,
                        GradeAuditService gradeAuditService,
                        GradeApprovalService gradeApprovalService) {
        this.assessmentRepository = assessmentRepository;
        this.scoreRepository = scoreRepository;
        this.classSectionRepository = classSectionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.publicationRepository = publicationRepository;
        this.auditLogRepository = auditLogRepository;
        this.summaryRepository = summaryRepository;
        this.calculationService = calculationService;
        this.gradeAuditService = gradeAuditService;
        this.gradeApprovalService = gradeApprovalService;
    }

    /**
     * Retrieves the matrix gradebook for a class section.
     */
    @Transactional(readOnly = true)
    public GradebookMatrixDTO getGradebookMatrix(Long sectionId, Long requestingUserId, boolean isAdmin) {
        ClassSection section = classSectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + sectionId));

        if (!isAdmin) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to view this gradebook.");
            }
        }

        GradebookMatrixDTO matrix = new GradebookMatrixDTO();
        matrix.setClassSectionId(section.getId());
        matrix.setSectionName(section.getSectionCode());
        matrix.setCourseCode(section.getCourse().getCode());
        matrix.setCourseTitle(section.getCourse().getTitle());
        matrix.setCredits(section.getCourse().getCredits());
        matrix.setSemester(section.getSemester());
        matrix.setAcademicYear(section.getAcademicYear());
        matrix.setLecturerName(section.getLecturer() != null ? section.getLecturer().getDisplayName() : "Faculty");
        matrix.setLecturerId(section.getLecturer() != null ? section.getLecturer().getId() : null);

        // Publication details
        Optional<GradePublication> pubOpt = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(sectionId);
        if (pubOpt.isPresent()) {
            GradePublication pub = pubOpt.get();
            matrix.setPublicationId(pub.getId());
            matrix.setPublicationStatus(pub.getStatus());
            matrix.setSubmittedBy(pub.getSubmittedBy());
            matrix.setSubmittedAt(pub.getSubmittedAt());
            matrix.setReviewedBy(pub.getReviewedBy());
            matrix.setReviewedAt(pub.getReviewedAt());
            matrix.setPublishedBy(pub.getPublishedByUsername());
            matrix.setPublishedAt(pub.getPublishedAt());
            matrix.setRejectionReason(pub.getRejectionReason());
            matrix.setRemarks(pub.getRemarks());
        } else {
            matrix.setPublicationStatus(PublicationStatus.DRAFT);
        }

        // Assessments
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(sectionId);
        List<GradebookMatrixDTO.AssessmentHeaderDTO> assessmentHeaders = new ArrayList<>();
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (Assessment a : assessments) {
            assessmentHeaders.add(new GradebookMatrixDTO.AssessmentHeaderDTO(
                    a.getId(), a.getTitle(), a.getType(), a.getMaxScore(), a.getWeightPercentage(), a.isPublished()
            ));
            if (a.getWeightPercentage() != null) {
                totalWeight = totalWeight.add(a.getWeightPercentage());
            }
        }
        matrix.setAssessments(assessmentHeaders);
        matrix.setTotalWeight(totalWeight.setScale(2, RoundingMode.HALF_UP));
        matrix.setWeightValid(totalWeight.compareTo(new BigDecimal("100.00")) == 0);

        // Enrolled students
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);
        matrix.setTotalEnrolled(enrollments.size());

        // Scores map: studentId -> (assessmentId -> AssessmentScore)
        List<AssessmentScore> allScores = scoreRepository.findByAssessmentClassSectionId(sectionId);
        Map<Long, Map<Long, AssessmentScore>> scoresByStudent = allScores.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getStudent().getId(),
                        Collectors.toMap(s -> s.getAssessment().getId(), s -> s, (s1, s2) -> s1)
                ));

        // Summaries map
        Map<Long, CourseGradeSummary> summaryByStudent = (summaryRepository != null)
                ? summaryRepository.findByClassSectionId(sectionId).stream()
                    .collect(Collectors.toMap(s -> s.getStudent().getId(), s -> s, (s1, s2) -> s1))
                : Collections.emptyMap();

        int fullyGradedCount = 0;
        List<GradebookMatrixDTO.StudentRowDTO> studentRows = new ArrayList<>();

        for (Enrollment e : enrollments) {
            Student s = e.getStudent();
            GradebookMatrixDTO.StudentRowDTO row = new GradebookMatrixDTO.StudentRowDTO();
            row.setStudentId(s.getId());
            row.setStudentCode(s.getStudentCode());
            row.setFullName(s.getFullName());

            Map<Long, AssessmentScore> studentScores = scoresByStudent.getOrDefault(s.getId(), Map.of());
            boolean studentFullyGraded = true;
            BigDecimal calculatedTotal = BigDecimal.ZERO;

            for (Assessment a : assessments) {
                AssessmentScore scoreRec = studentScores.get(a.getId());
                GradebookMatrixDTO.ScoreItemDTO item = new GradebookMatrixDTO.ScoreItemDTO();
                item.setMaxScore(a.getMaxScore());
                item.setWeightPercentage(a.getWeightPercentage());

                if (scoreRec != null && scoreRec.getScore() != null) {
                    BigDecimal sc = scoreRec.getScore();
                    item.setScore(sc);
                    item.setFeedback(scoreRec.getFeedback());
                    item.setGradingStatus("GRADED");

                    if (a.getMaxScore() != null && a.getMaxScore().compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal pct = sc.divide(a.getMaxScore(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100.00")).setScale(2, RoundingMode.HALF_UP);
                        BigDecimal contrib = calculationService.calculateAssessmentContribution(sc, a.getMaxScore(), a.getWeightPercentage());
                        item.setPercentage(pct);
                        item.setContribution(contrib);
                        calculatedTotal = calculatedTotal.add(contrib);
                    }
                } else {
                    item.setScore(null);
                    item.setGradingStatus("NOT_GRADED");
                    studentFullyGraded = false;
                }
                row.getScores().put(a.getId(), item);
            }

            if (studentFullyGraded && !assessments.isEmpty()) {
                fullyGradedCount++;
            }

            CourseGradeSummary summary = summaryByStudent.get(s.getId());
            if (summary != null) {
                row.setTotalPercentage(summary.getFinalPercentage());
                row.setLetterGrade(summary.getLetterGrade());
                row.setGradePoint(summary.getGradePoints());
                row.setCalculationStatus(summary.getCalculationStatus());
            } else {
                row.setTotalPercentage(calculatedTotal.setScale(2, RoundingMode.HALF_UP));
                if (studentFullyGraded && matrix.isWeightValid() && !assessments.isEmpty()) {
                    row.setCalculationStatus(GradeCalculationStatus.CALCULATED);
                    GradingScale scale = calculationService.resolveGradeScale(calculatedTotal);
                    if (scale != null) {
                        row.setLetterGrade(scale.getGradeLetter());
                        row.setGradePoint(scale.getGradePoint());
                    }
                } else if (!matrix.isWeightValid()) {
                    row.setCalculationStatus(GradeCalculationStatus.POLICY_VIOLATION);
                } else {
                    row.setCalculationStatus(GradeCalculationStatus.INCOMPLETE);
                }
            }

            studentRows.add(row);
        }

        matrix.setStudents(studentRows);
        matrix.setTotalFullyGraded(fullyGradedCount);

        return matrix;
    }

    /**
     * Gets grade entry rows for a specific assessment.
     */
    @Transactional(readOnly = true)
    @org.springframework.security.access.prepost.PreAuthorize("@academicAccess.canManageAssessment(authentication, #assessmentId)")
    public List<GradeEntryRowDTO> getAssessmentGradeSheet(Long assessmentId) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        Long sectionId = assessment.getClassSection().getId();
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);
        List<Student> students = enrollments.stream().map(Enrollment::getStudent).collect(Collectors.toList());

        Map<Long, AssessmentScore> scoreMap = scoreRepository.findByAssessmentIdOrderByStudentLastNameAsc(assessmentId)
                .stream().collect(Collectors.toMap(s -> s.getStudent().getId(), s -> s, (s1, s2) -> s1));

        List<GradeEntryRowDTO> rows = new ArrayList<>();
        for (Student s : students) {
            AssessmentScore scoreRecord = scoreMap.get(s.getId());
            BigDecimal score = (scoreRecord != null) ? scoreRecord.getScore() : null;
            String feedback = (scoreRecord != null) ? scoreRecord.getFeedback() : "";
            rows.add(new GradeEntryRowDTO(s.getId(), s.getStudentCode(), s.getFullName(), score, assessment.getMaxScore(), feedback));
        }

        return rows;
    }

    /**
     * Saves draft scores for an assessment.
     */
    public void saveDraftScores(Long assessmentId, List<GradeEntryForm> entries, String operatorUsername,
                                Long requestingUserId, boolean isAdmin) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        ClassSection section = assessment.getClassSection();
        if (!isAdmin) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to enter grades for this assessment.");
            }
        }

        // Check publication status: editing not allowed if already officially published
        Optional<GradePublication> pubOpt = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(section.getId());
        if (pubOpt.isPresent() && pubOpt.get().getStatus() == PublicationStatus.PUBLISHED) {
            throw new IllegalStateException("Gradebook is officially published. You must use the official Grade Correction workflow.");
        }

        BigDecimal maxScore = assessment.getMaxScore();
        int savedCount = 0;

        for (GradeEntryForm entry : entries) {
            Long studentId = entry.getStudentId();
            BigDecimal score = entry.getScore();
            String feedback = entry.getFeedback();

            if (score != null) {
                if (score.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Obtained score cannot be negative for student ID: " + studentId);
                }
                if (score.compareTo(maxScore) > 0) {
                    throw new IllegalArgumentException("Obtained score (" + score + ") exceeds maximum score (" + maxScore + ") for student ID: " + studentId);
                }
            }

            if (!enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, section.getId())) {
                continue;
            }

            Student student = studentRepository.findById(studentId).orElse(null);
            if (student == null) continue;

            Optional<AssessmentScore> scoreOpt = scoreRepository.findByAssessmentIdAndStudentId(assessmentId, studentId);
            BigDecimal oldScore = null;
            AssessmentScore savedScore;

            if (scoreOpt.isPresent()) {
                AssessmentScore existing = scoreOpt.get();
                oldScore = existing.getScore();
                existing.setScore(score);
                existing.setFeedback(feedback);
                existing.setGradedBy(operatorUsername);
                existing.setGradedAt(LocalDateTime.now());
                savedScore = scoreRepository.save(existing);
            } else {
                AssessmentScore newScore = new AssessmentScore(assessment, student, score, operatorUsername, feedback);
                savedScore = scoreRepository.save(newScore);
            }

            // Audit log
            if (gradeAuditService != null) {
                gradeAuditService.logScoreEntry(savedScore.getId(), section.getId(), oldScore, score,
                        "Saved draft score", operatorUsername, "127.0.0.1");
            }

            savedCount++;
        }

        // Invalidate prior approval if status was APPROVED, SUBMITTED, or UNDER_REVIEW
        if (gradeApprovalService != null) {
            gradeApprovalService.invalidateApprovalIfModified(section.getId(), operatorUsername);
        }

        // Recompute course grade summaries
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(section.getId());
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(section.getId(), EnrollmentStatus.ENROLLED);
        List<AssessmentScore> allScores = scoreRepository.findByAssessmentClassSectionId(section.getId());
        calculationService.calculateAndSaveSectionSummaries(section, assessments, enrollments, allScores);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ASSESSMENT_SCORES_SAVED",
                "Assessment",
                assessmentId,
                "Saved marks and feedback for " + savedCount + " students in assessment '" + assessment.getTitle() + "'",
                "127.0.0.1"
        ));
    }

    /**
     * Backward-compatible save method used by earlier tests.
     */
    @org.springframework.security.access.prepost.PreAuthorize("@academicAccess.canManageAssessment(authentication, #assessmentId)")
    public void saveAssessmentScores(Long assessmentId,
                                     Map<Long, BigDecimal> scores,
                                     Map<Long, String> feedbacks,
                                     String operatorUsername) {
        List<GradeEntryForm> forms = new ArrayList<>();
        if (scores != null) {
            for (Map.Entry<Long, BigDecimal> entry : scores.entrySet()) {
                String fb = (feedbacks != null) ? feedbacks.get(entry.getKey()) : null;
                forms.add(new GradeEntryForm(entry.getKey(), entry.getValue(), fb));
            }
        }
        saveDraftScores(assessmentId, forms, operatorUsername, null, true);
    }

    /**
     * Submits a formal grade correction for an already published gradebook.
     */
    public void correctPublishedScore(GradeCorrectionForm form, String operatorUsername, Long requestingUserId, boolean isAdmin) {
        if (form.getReason() == null || form.getReason().trim().length() < 5) {
            throw new IllegalArgumentException("Correction reason must be at least 5 characters.");
        }

        AssessmentScore scoreRecord;
        if (form.getAssessmentScoreId() != null) {
            scoreRecord = scoreRepository.findById(form.getAssessmentScoreId())
                    .orElseThrow(() -> new IllegalArgumentException("Assessment score record not found with ID: " + form.getAssessmentScoreId()));
        } else if (form.getAssessmentId() != null && form.getStudentId() != null) {
            scoreRecord = scoreRepository.findByAssessmentIdAndStudentId(form.getAssessmentId(), form.getStudentId())
                    .orElseThrow(() -> new IllegalArgumentException("Assessment score record not found for assessment " + form.getAssessmentId() + " and student " + form.getStudentId()));
        } else {
            throw new IllegalArgumentException("Assessment score identification is required.");
        }

        Assessment assessment = scoreRecord.getAssessment();
        ClassSection section = assessment.getClassSection();

        if (!isAdmin) {
            if (section.getLecturer() == null || !section.getLecturer().getId().equals(requestingUserId)) {
                throw new AccessDeniedException("You are not authorized to correct grades for this class section.");
            }
        }

        BigDecimal newScore = form.getNewScore();
        BigDecimal maxScore = assessment.getMaxScore();
        if (newScore != null) {
            if (newScore.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Corrected score cannot be negative.");
            }
            if (newScore.compareTo(maxScore) > 0) {
                throw new IllegalArgumentException("Corrected score (" + newScore + ") cannot exceed max score (" + maxScore + ").");
            }
        }

        BigDecimal oldScore = scoreRecord.getScore();
        scoreRecord.setScore(newScore);
        scoreRecord.setGradedBy(operatorUsername);
        scoreRecord.setGradedAt(LocalDateTime.now());
        scoreRepository.save(scoreRecord);

        // Audit log post-publication correction
        if (gradeAuditService != null) {
            gradeAuditService.logScoreCorrection(scoreRecord.getId(), section.getId(), oldScore, newScore,
                    form.getReason().trim(), operatorUsername, "127.0.0.1");
        }

        // Recompute course summaries
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(section.getId());
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(section.getId(), EnrollmentStatus.ENROLLED);
        List<AssessmentScore> allScores = scoreRepository.findByAssessmentClassSectionId(section.getId());
        calculationService.calculateAndSaveSectionSummaries(section, assessments, enrollments, allScores);
    }

    /**
     * Publishes class section grades directly (admin direct shortcut or automated workflow).
     */
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public void publishClassSectionGrades(Long classSectionId, String operatorUsername, String remarks) {
        ClassSection section = classSectionRepository.findById(classSectionId)
                .orElseThrow(() -> new IllegalArgumentException("Class section not found"));

        GradePublication pub = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(classSectionId)
                .orElseThrow(() -> new IllegalStateException("Gradebook must be submitted and approved before publication."));

        if (pub.getStatus() != PublicationStatus.APPROVED) {
            throw new IllegalStateException("Only approved gradebooks can be published.");
        }
        if (gradeApprovalService != null) {
            gradeApprovalService.publishApprovedGradebook(pub.getId(), operatorUsername, remarks);
            return;
        }
        pub.setStatus(PublicationStatus.PUBLISHED);
        pub.setPublishedByUsername(operatorUsername);
        pub.setPublishedAt(LocalDateTime.now());
        pub.setRemarks(remarks);
        publicationRepository.save(pub);

        // Mark all assessments of this section as published
        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(classSectionId);
        for (Assessment a : assessments) {
            a.setPublished(true);
            a.setPublicationStatus(ResultPublicationStatus.PUBLISHED);
            assessmentRepository.save(a);
        }

        if (gradeAuditService != null) {
            gradeAuditService.logPublicationAction(pub.getId(), classSectionId, "GRADES_PUBLISHED",
                    "Direct publication: " + remarks, operatorUsername, "127.0.0.1");
        } else if (auditLogRepository != null) {
            auditLogRepository.save(new AcademicAuditLog(operatorUsername, "GRADES_PUBLISHED", "GRADE_PUBLICATION",
                    pub.getId(), "Direct publication: " + remarks, "127.0.0.1"));
        }
    }

    @Transactional(readOnly = true)
    public boolean isSectionGradesPublished(Long classSectionId) {
        return publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(classSectionId)
                .map(p -> p.getStatus() == PublicationStatus.PUBLISHED)
                .orElseGet(() -> publicationRepository.existsByClassSectionIdAndStatus(classSectionId, PublicationStatus.PUBLISHED));
    }

    /**
     * Returns student's course grades. When onlyPublished is true, unpublished grades are strictly omitted.
     */
    @Transactional(readOnly = true)
    public List<StudentCourseGradeDTO> getStudentCourseGrades(Long studentId, boolean onlyPublished) {
        List<Enrollment> enrollments = enrollmentRepository.findEnrolledCoursesWithDetails(studentId, EnrollmentStatus.ENROLLED);
        List<StudentCourseGradeDTO> courseGrades = new ArrayList<>();

        for (Enrollment e : enrollments) {
            ClassSection section = e.getClassSection();
            Optional<GradePublication> pubOpt = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(section.getId());
            // An older publication must never override a newer draft/review state.
            boolean isPublished = pubOpt.map(p -> p.getStatus() == PublicationStatus.PUBLISHED)
                    .orElseGet(() -> publicationRepository.existsByClassSectionIdAndStatus(section.getId(), PublicationStatus.PUBLISHED));

            if (onlyPublished && !isPublished) {
                continue; // Strictly omit unpublished courses for student view
            }

            StudentCourseGradeDTO dto = new StudentCourseGradeDTO();
            dto.setClassSectionId(section.getId());
            dto.setCourseCode(section.getCourse().getCode());
            dto.setCourseTitle(section.getCourse().getTitle());
            dto.setCredits(section.getCourse().getCredits());
            dto.setSemester(section.getSemester());
            dto.setSectionCode(section.getSectionCode());
            dto.setLecturerName(section.getLecturer() != null ? section.getLecturer().getDisplayName() : "Faculty");
            dto.setPublished(isPublished);
            dto.setPublicationStatus(pubOpt.map(GradePublication::getStatus).orElse(PublicationStatus.DRAFT));
            dto.setPublicationDate(pubOpt.map(GradePublication::getPublishedAt).orElse(null));

            // Summary lookup
            Optional<CourseGradeSummary> summaryOpt = (summaryRepository != null)
                    ? summaryRepository.findByClassSectionIdAndStudentId(section.getId(), studentId)
                    : Optional.empty();
            if (summaryOpt.isPresent()) {
                CourseGradeSummary sum = summaryOpt.get();
                dto.setWeightedScore(sum.getFinalPercentage());
                dto.setGradeLetter(sum.getLetterGrade());
                dto.setGradePoint(sum.getGradePoints());
                dto.setCalculationStatus(sum.getCalculationStatus());
                dto.setMissingComponents(sum.getMissingComponents());
            }

            // Individual assessment scores
            List<AssessmentScore> scores = scoreRepository.findAllStudentScoresBySection(studentId, section.getId());
            for (AssessmentScore scoreRec : scores) {
                Assessment a = scoreRec.getAssessment();
                if (onlyPublished && !a.isPublished()) {
                    continue; // Skip unpublished assessments for student view
                }

                BigDecimal obtained = scoreRec.getScore();
                BigDecimal pct = null;
                BigDecimal contribution = BigDecimal.ZERO;

                if (obtained != null && a.getMaxScore() != null && a.getMaxScore().compareTo(BigDecimal.ZERO) > 0) {
                    pct = obtained.divide(a.getMaxScore(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100.00")).setScale(2, RoundingMode.HALF_UP);
                    contribution = calculationService.calculateAssessmentContribution(obtained, a.getMaxScore(), a.getWeightPercentage());
                }

                String gradingStatus = (obtained != null) ? "GRADED" : "NOT_GRADED";
                dto.getAssessmentScores().add(new StudentAssessmentScoreDTO(
                        a.getId(), a.getTitle(), a.getType(), a.getMaxScore(),
                        a.getWeightPercentage(), obtained, pct, contribution,
                        scoreRec.getFeedback(), gradingStatus, a.isPublished()));
            }

            courseGrades.add(dto);
        }

        return courseGrades;
    }

    /**
     * Gets assigned class sections for a lecturer with current grade publication status.
     */
    @Transactional(readOnly = true)
    public List<GradeReviewDTO> getAssignedSectionsForLecturer(Long lecturerUserId) {
        List<ClassSection> sections = classSectionRepository.findAll().stream()
                .filter(s -> s.getLecturer() != null && s.getLecturer().getId().equals(lecturerUserId))
                .collect(Collectors.toList());

        return convertSectionsToReviewDTOs(sections);
    }

    /**
     * Gets all class sections for admin review portal with filters.
     */
    @Transactional(readOnly = true)
    public List<GradeReviewDTO> getAdminGradeReviewList(Long courseId, String semester, Long lecturerId, PublicationStatus status) {
        List<GradePublication> pubs = publicationRepository.findFilteredPublications(courseId, semester, lecturerId, status);
        List<GradeReviewDTO> reviewDTOs = new ArrayList<>();

        for (GradePublication pub : pubs) {
            ClassSection sec = pub.getClassSection();
            GradeReviewDTO dto = new GradeReviewDTO();
            dto.setPublicationId(pub.getId());
            dto.setClassSectionId(sec.getId());
            dto.setSectionCode(sec.getSectionCode());
            dto.setCourseCode(sec.getCourse().getCode());
            dto.setCourseTitle(sec.getCourse().getTitle());
            dto.setCredits(sec.getCourse().getCredits());
            dto.setLecturerName(sec.getLecturer() != null ? sec.getLecturer().getDisplayName() : "Unassigned");
            dto.setSemester(sec.getSemester());
            dto.setAcademicYear(sec.getAcademicYear());
            dto.setStatus(pub.getStatus());
            dto.setSubmittedBy(pub.getSubmittedBy());
            dto.setSubmittedAt(pub.getSubmittedAt());
            dto.setReviewedBy(pub.getReviewedBy());
            dto.setReviewedAt(pub.getReviewedAt());
            dto.setPublishedBy(pub.getPublishedByUsername());
            dto.setPublishedAt(pub.getPublishedAt());
            dto.setRejectionReason(pub.getRejectionReason());
            dto.setRemarks(pub.getRemarks());

            // Metrics
            List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sec.getId(), EnrollmentStatus.ENROLLED);
            dto.setTotalStudents(enrollments.size());

            long fullyCalculated = (summaryRepository != null)
                    ? summaryRepository.countByClassSectionIdAndCalculationStatus(sec.getId(), GradeCalculationStatus.CALCULATED)
                    : 0;
            dto.setTotalGraded((int) fullyCalculated);

            List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(sec.getId());
            BigDecimal totalWeight = calculationService.calculateTotalAssessmentWeight(assessments);
            dto.setTotalWeightPercentage(totalWeight);
            dto.setCompliant(calculationService.isSectionWeightValid(assessments) && enrollments.size() > 0 && fullyCalculated == enrollments.size());

            reviewDTOs.add(dto);
        }

        return reviewDTOs;
    }

    private List<GradeReviewDTO> convertSectionsToReviewDTOs(List<ClassSection> sections) {
        List<GradeReviewDTO> dtos = new ArrayList<>();
        for (ClassSection sec : sections) {
            GradeReviewDTO dto = new GradeReviewDTO();
            dto.setClassSectionId(sec.getId());
            dto.setSectionCode(sec.getSectionCode());
            dto.setCourseCode(sec.getCourse().getCode());
            dto.setCourseTitle(sec.getCourse().getTitle());
            dto.setCredits(sec.getCourse().getCredits());
            dto.setLecturerName(sec.getLecturer() != null ? sec.getLecturer().getDisplayName() : "Unassigned");
            dto.setSemester(sec.getSemester());
            dto.setAcademicYear(sec.getAcademicYear());

            Optional<GradePublication> pubOpt = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(sec.getId());
            if (pubOpt.isPresent()) {
                GradePublication pub = pubOpt.get();
                dto.setPublicationId(pub.getId());
                dto.setStatus(pub.getStatus());
                dto.setSubmittedBy(pub.getSubmittedBy());
                dto.setSubmittedAt(pub.getSubmittedAt());
                dto.setReviewedBy(pub.getReviewedBy());
                dto.setReviewedAt(pub.getReviewedAt());
                dto.setPublishedBy(pub.getPublishedByUsername());
                dto.setPublishedAt(pub.getPublishedAt());
                dto.setRejectionReason(pub.getRejectionReason());
                dto.setRemarks(pub.getRemarks());
            } else {
                dto.setStatus(PublicationStatus.DRAFT);
            }

            List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sec.getId(), EnrollmentStatus.ENROLLED);
            dto.setTotalStudents(enrollments.size());

            long fullyCalculated = (summaryRepository != null)
                    ? summaryRepository.countByClassSectionIdAndCalculationStatus(sec.getId(), GradeCalculationStatus.CALCULATED)
                    : 0;
            dto.setTotalGraded((int) fullyCalculated);

            List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(sec.getId());
            BigDecimal totalWeight = calculationService.calculateTotalAssessmentWeight(assessments);
            dto.setTotalWeightPercentage(totalWeight);
            dto.setCompliant(calculationService.isSectionWeightValid(assessments));

            dtos.add(dto);
        }
        return dtos;
    }
}
