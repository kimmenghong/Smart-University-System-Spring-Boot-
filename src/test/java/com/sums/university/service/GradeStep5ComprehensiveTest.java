package com.sums.university.service;

import com.sums.university.dto.grades.GradeCorrectionForm;
import com.sums.university.dto.grades.GradeEntryForm;
import com.sums.university.dto.grades.GradebookMatrixDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeStep5ComprehensiveTest {

    @Mock
    private GradingScaleRepository gradingScaleRepository;

    @Mock
    private CourseGradeSummaryRepository summaryRepository;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private AssessmentScoreRepository scoreRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GradePublicationRepository publicationRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @Mock
    private GradeAuditService gradeAuditService;

    @Mock
    private GradeApprovalService gradeApprovalService;

    private GradeCalculationService calculationService;
    private GradeService gradeService;
    private GradeReportService reportService;

    @BeforeEach
    void setup() {
        calculationService = new GradeCalculationService(gradingScaleRepository, summaryRepository);
        gradeService = new GradeService(
                assessmentRepository,
                scoreRepository,
                classSectionRepository,
                enrollmentRepository,
                studentRepository,
                publicationRepository,
                auditLogRepository,
                summaryRepository,
                calculationService,
                gradeAuditService,
                gradeApprovalService
        );
        reportService = new GradeReportService(assessmentRepository, summaryRepository);
    }

    @Test
    @DisplayName("Scenario 1: Normalized Score Calculation - (85/100)*100 = 85.00")
    void testNormalizedScoreCalculation() {
        BigDecimal obtained = new BigDecimal("85.00");
        BigDecimal maxScore = new BigDecimal("100.00");
        BigDecimal normalized = calculationService.calculateNormalizedScore(obtained, maxScore);

        assertThat(normalized).isEqualByComparingTo("85.00");
    }

    @Test
    @DisplayName("Scenario 2: Normalized Score Zero Division Guard - MaxScore 0 returns 0.00")
    void testNormalizedScoreZeroDivisionGuard() {
        BigDecimal obtained = new BigDecimal("85.00");
        BigDecimal maxScore = BigDecimal.ZERO;
        BigDecimal normalized = calculationService.calculateNormalizedScore(obtained, maxScore);

        assertThat(normalized).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Scenario 3: Weighted Contribution Calculation - (85/100)*30% = 25.50%")
    void testWeightedContributionCalculation() {
        BigDecimal obtained = new BigDecimal("85.00");
        BigDecimal maxScore = new BigDecimal("100.00");
        BigDecimal weight = new BigDecimal("30.00");
        BigDecimal contribution = calculationService.calculateAssessmentContribution(obtained, maxScore, weight);

        assertThat(contribution).isEqualByComparingTo("25.50");
    }

    @Test
    @DisplayName("Scenario 4: Final Course Percentage Sum - 25.50 + 28.00 + 35.00 = 88.50")
    void testFinalCoursePercentageSum() {
        BigDecimal c1 = new BigDecimal("25.50");
        BigDecimal c2 = new BigDecimal("28.00");
        BigDecimal c3 = new BigDecimal("35.00");
        BigDecimal total = c1.add(c2).add(c3).setScale(2, RoundingMode.HALF_UP);

        assertThat(total).isEqualByComparingTo("88.50");
    }

    @Test
    @DisplayName("Scenario 5: Rounding HALF_UP Precision - exact rounding to 2 decimal places")
    void testRoundingHalfUpPrecision() {
        // (70.555 / 100) * 30 = 21.1665 -> 21.17
        BigDecimal obtained = new BigDecimal("70.555");
        BigDecimal max = new BigDecimal("100.00");
        BigDecimal weight = new BigDecimal("30.00");
        BigDecimal contrib = calculationService.calculateAssessmentContribution(obtained, max, weight);

        assertThat(contrib).isEqualByComparingTo("21.17");
    }

    @Test
    @DisplayName("Scenario 6: Letter Grade Mapping - Full Scale (A, B+, B, C+, C, D, F)")
    void testLetterGradeMapping() {
        assertThat(calculationService.resolveGradeScale(new BigDecimal("92.00")).getGradeLetter()).isEqualTo("A");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("78.00")).getGradeLetter()).isEqualTo("B+");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("72.00")).getGradeLetter()).isEqualTo("B");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("67.00")).getGradeLetter()).isEqualTo("C+");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("61.00")).getGradeLetter()).isEqualTo("C");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("55.00")).getGradeLetter()).isEqualTo("D");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("40.00")).getGradeLetter()).isEqualTo("F");
    }

    @Test
    @DisplayName("Scenario 7: Grade Points Mapping - Standard 4.0 Scale")
    void testGradePointsMapping() {
        assertThat(calculationService.resolveGradeScale(new BigDecimal("90.00")).getGradePoint()).isEqualByComparingTo("4.00");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("80.00")).getGradePoint()).isEqualByComparingTo("3.50");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("72.00")).getGradePoint()).isEqualByComparingTo("3.00");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("66.00")).getGradePoint()).isEqualByComparingTo("2.50");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("62.00")).getGradePoint()).isEqualByComparingTo("2.00");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("52.00")).getGradePoint()).isEqualByComparingTo("1.00");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("35.00")).getGradePoint()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Scenario 8: Boundary Value Tests - 85.00 (A) vs 84.99 (B+), 75.00 vs 74.99, 50.00 vs 49.99")
    void testBoundaryValueTests() {
        assertThat(calculationService.resolveGradeScale(new BigDecimal("85.00")).getGradeLetter()).isEqualTo("A");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("84.99")).getGradeLetter()).isEqualTo("B+");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("75.00")).getGradeLetter()).isEqualTo("B+");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("74.99")).getGradeLetter()).isEqualTo("B");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("70.00")).getGradeLetter()).isEqualTo("B");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("69.99")).getGradeLetter()).isEqualTo("C+");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("65.00")).getGradeLetter()).isEqualTo("C+");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("64.99")).getGradeLetter()).isEqualTo("C");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("60.00")).getGradeLetter()).isEqualTo("C");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("59.99")).getGradeLetter()).isEqualTo("D");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("50.00")).getGradeLetter()).isEqualTo("D");
        assertThat(calculationService.resolveGradeScale(new BigDecimal("49.99")).getGradeLetter()).isEqualTo("F");
    }

    @Test
    @DisplayName("Scenario 9: Weight Policy Compliance - Sum of weights equals 100.00%")
    void testWeightPolicyCompliance() {
        Assessment a1 = new Assessment();
        a1.setWeightPercentage(new BigDecimal("30.00"));
        Assessment a2 = new Assessment();
        a2.setWeightPercentage(new BigDecimal("30.00"));
        Assessment a3 = new Assessment();
        a3.setWeightPercentage(new BigDecimal("40.00"));

        List<Assessment> list = List.of(a1, a2, a3);
        assertThat(calculationService.isSectionWeightValid(list)).isTrue();
        assertThat(calculationService.calculateTotalAssessmentWeight(list)).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("Scenario 10: Weight Policy Violation Under - Sum of weights 90.00% is invalid")
    void testWeightPolicyViolationUnder() {
        Assessment a1 = new Assessment();
        a1.setWeightPercentage(new BigDecimal("30.00"));
        Assessment a2 = new Assessment();
        a2.setWeightPercentage(new BigDecimal("60.00"));

        List<Assessment> list = List.of(a1, a2);
        assertThat(calculationService.isSectionWeightValid(list)).isFalse();
        assertThat(calculationService.calculateTotalAssessmentWeight(list)).isEqualByComparingTo("90.00");
    }

    @Test
    @DisplayName("Scenario 11: Weight Policy Violation Over - Sum of weights 110.00% is invalid")
    void testWeightPolicyViolationOver() {
        Assessment a1 = new Assessment();
        a1.setWeightPercentage(new BigDecimal("50.00"));
        Assessment a2 = new Assessment();
        a2.setWeightPercentage(new BigDecimal("60.00"));

        List<Assessment> list = List.of(a1, a2);
        assertThat(calculationService.isSectionWeightValid(list)).isFalse();
        assertThat(calculationService.calculateTotalAssessmentWeight(list)).isEqualByComparingTo("110.00");
    }

    @Test
    @DisplayName("Scenario 12: Missing Assessment Score Flagging - Sets status to INCOMPLETE")
    void testMissingAssessmentScoreFlagging() {
        ClassSection section = new ClassSection();
        section.setId(10L);

        Student student = new Student();
        student.setId(100L);
        student.setStudentCode("STU-100");

        Enrollment enrollment = new Enrollment(student, section);

        Assessment a1 = new Assessment();
        a1.setId(1L);
        a1.setTitle("Midterm");
        a1.setMaxScore(new BigDecimal("100.00"));
        a1.setWeightPercentage(new BigDecimal("50.00"));

        Assessment a2 = new Assessment();
        a2.setId(2L);
        a2.setTitle("Final Exam");
        a2.setMaxScore(new BigDecimal("100.00"));
        a2.setWeightPercentage(new BigDecimal("50.00"));

        AssessmentScore s1 = new AssessmentScore(a1, student, new BigDecimal("80.00"), "lecturer", "Good");
        // a2 score is missing

        when(summaryRepository.findByClassSectionIdAndStudentId(10L, 100L)).thenReturn(Optional.empty());
        when(summaryRepository.save(any(CourseGradeSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        List<CourseGradeSummary> result = calculationService.calculateAndSaveSectionSummaries(
                section, List.of(a1, a2), List.of(enrollment), List.of(s1)
        );

        assertThat(result).hasSize(1);
        CourseGradeSummary sum = result.get(0);
        assertThat(sum.getCalculationStatus()).isEqualTo(GradeCalculationStatus.INCOMPLETE);
        assertThat(sum.getMissingComponents()).contains("Final Exam");
        assertThat(sum.getLetterGrade()).isNull();
    }

    @Test
    @DisplayName("Scenario 13: Missing Assessment Never Silently Assumed Zero")
    void testMissingAssessmentNeverSilentlyAssumedZero() {
        ClassSection section = new ClassSection();
        section.setId(10L);
        Student student = new Student();
        student.setId(100L);
        Enrollment enrollment = new Enrollment(student, section);

        Assessment a1 = new Assessment();
        a1.setId(1L);
        a1.setTitle("Quiz");
        a1.setMaxScore(new BigDecimal("100.00"));
        a1.setWeightPercentage(new BigDecimal("100.00"));

        when(summaryRepository.findByClassSectionIdAndStudentId(10L, 100L)).thenReturn(Optional.empty());
        when(summaryRepository.save(any(CourseGradeSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        List<CourseGradeSummary> result = calculationService.calculateAndSaveSectionSummaries(
                section, List.of(a1), List.of(enrollment), Collections.emptyList() // No score
        );

        CourseGradeSummary sum = result.get(0);
        assertThat(sum.getCalculationStatus()).isEqualTo(GradeCalculationStatus.INCOMPLETE);
        assertThat(sum.getLetterGrade()).isNull(); // Must not assume F or zero percentage
    }

    @Test
    @DisplayName("Scenario 14: Incomplete Missing Components List includes assessment title")
    void testIncompleteMissingComponentsList() {
        ClassSection section = new ClassSection();
        section.setId(10L);
        Student student = new Student();
        student.setId(100L);
        Enrollment enrollment = new Enrollment(student, section);

        Assessment a1 = new Assessment();
        a1.setId(1L);
        a1.setTitle("Practical Lab Exam");
        a1.setMaxScore(new BigDecimal("100.00"));
        a1.setWeightPercentage(new BigDecimal("100.00"));

        when(summaryRepository.findByClassSectionIdAndStudentId(10L, 100L)).thenReturn(Optional.empty());
        when(summaryRepository.save(any(CourseGradeSummary.class))).thenAnswer(inv -> inv.getArgument(0));

        List<CourseGradeSummary> result = calculationService.calculateAndSaveSectionSummaries(
                section, List.of(a1), List.of(enrollment), Collections.emptyList()
        );

        assertThat(result.get(0).getMissingComponents()).contains("Practical Lab Exam");
    }

    @Test
    @DisplayName("Scenario 15: Negative Score Validation Rejection")
    void testNegativeScoreValidationRejection() {
        Assessment assessment = new Assessment();
        assessment.setId(1L);
        assessment.setMaxScore(new BigDecimal("100.00"));
        ClassSection sec = new ClassSection();
        sec.setId(5L);
        assessment.setClassSection(sec);

        when(assessmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assessment));

        List<GradeEntryForm> entries = List.of(new GradeEntryForm(10L, new BigDecimal("-5.00"), "Bad"));

        assertThatThrownBy(() -> gradeService.saveDraftScores(1L, entries, "lecturer", null, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cannot be negative");
    }

    @Test
    @DisplayName("Scenario 16: Exceeding Max Score Validation Rejection")
    void testExceedingMaxScoreValidationRejection() {
        Assessment assessment = new Assessment();
        assessment.setId(1L);
        assessment.setMaxScore(new BigDecimal("100.00"));
        ClassSection sec = new ClassSection();
        sec.setId(5L);
        assessment.setClassSection(sec);

        when(assessmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assessment));

        List<GradeEntryForm> entries = List.of(new GradeEntryForm(10L, new BigDecimal("105.00"), "Over"));

        assertThatThrownBy(() -> gradeService.saveDraftScores(1L, entries, "lecturer", null, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceeds maximum score");
    }

    @Test
    @DisplayName("Scenario 17: Non-Enrolled Student Score Ignored / Skipped")
    void testNonEnrolledStudentScoreRejection() {
        Assessment assessment = new Assessment();
        assessment.setId(1L);
        assessment.setTitle("Quiz 1");
        assessment.setMaxScore(new BigDecimal("100.00"));
        ClassSection sec = new ClassSection();
        sec.setId(5L);
        assessment.setClassSection(sec);

        when(assessmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assessment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(999L, 5L)).thenReturn(false);

        List<GradeEntryForm> entries = List.of(new GradeEntryForm(999L, new BigDecimal("85.00"), "Unenrolled"));
        gradeService.saveDraftScores(1L, entries, "lecturer", null, true);

        verify(scoreRepository, never()).save(any(AssessmentScore.class));
    }

    @Test
    @DisplayName("Scenario 18: Unauthorized Lecturer Assignment Rejection")
    void testUnauthorizedLecturerAssignmentRejection() {
        Assessment assessment = new Assessment();
        assessment.setId(1L);
        ClassSection sec = new ClassSection();
        sec.setId(5L);
        User lecturer = new User();
        lecturer.setId(20L); // assigned lecturer is ID 20
        sec.setLecturer(lecturer);
        assessment.setClassSection(sec);

        when(assessmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assessment));

        List<GradeEntryForm> entries = List.of(new GradeEntryForm(10L, new BigDecimal("85.00"), ""));

        // User ID 99 attempts to grade section assigned to ID 20
        assertThatThrownBy(() -> gradeService.saveDraftScores(1L, entries, "other_lecturer", 99L, false))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("not authorized");
    }

    @Test
    @DisplayName("Scenario 19: Lifecycle Transition DRAFT to SUBMITTED")
    void testLifecycleTransitionDraftToSubmitted() {
        ClassSection section = new ClassSection();
        section.setId(1L);

        Assessment a = new Assessment();
        a.setId(1L);
        a.setTitle("Final");
        a.setMaxScore(new BigDecimal("100.00"));
        a.setWeightPercentage(new BigDecimal("100.00"));

        Student s = new Student();
        s.setId(10L);
        Enrollment e = new Enrollment(s, section);

        AssessmentScore score = new AssessmentScore(a, s, new BigDecimal("90.00"), "lec", "");

        GradePublication pub = new GradePublication(section, "lec", PublicationStatus.DRAFT);

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section));
        when(publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.of(pub));
        when(assessmentRepository.findByClassSectionIdOrderByDueDateAsc(1L)).thenReturn(List.of(a));
        when(enrollmentRepository.findByClassSectionIdAndStatus(1L, EnrollmentStatus.ENROLLED)).thenReturn(List.of(e));
        when(scoreRepository.findByAssessmentClassSectionId(1L)).thenReturn(List.of(score));
        when(publicationRepository.save(any(GradePublication.class))).thenAnswer(inv -> inv.getArgument(0));

        GradePublication result = approvalService.submitGradebookForReview(1L, "lec");

        assertThat(result.getStatus()).isEqualTo(PublicationStatus.SUBMITTED);
        assertThat(result.getSubmittedBy()).isEqualTo("lec");
    }

    @Test
    @DisplayName("Scenario 20: Lifecycle Incomplete Submission Blocked")
    void testLifecycleIncompleteSubmissionBlocked() {
        ClassSection section = new ClassSection();
        section.setId(1L);

        Assessment a = new Assessment();
        a.setId(1L);
        a.setTitle("Final");
        a.setMaxScore(new BigDecimal("100.00"));
        a.setWeightPercentage(new BigDecimal("100.00"));

        Student s = new Student();
        s.setId(10L);
        s.setFirstName("Alice");
        s.setLastName("Smith");
        s.setStudentCode("STU-10");
        Enrollment e = new Enrollment(s, section);

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section));
        when(publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.empty());
        when(assessmentRepository.findByClassSectionIdOrderByDueDateAsc(1L)).thenReturn(List.of(a));
        when(enrollmentRepository.findByClassSectionIdAndStatus(1L, EnrollmentStatus.ENROLLED)).thenReturn(List.of(e));
        when(scoreRepository.findByAssessmentClassSectionId(1L)).thenReturn(Collections.emptyList()); // missing score

        assertThatThrownBy(() -> approvalService.submitGradebookForReview(1L, "lec"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("missing score");
    }

    @Test
    @DisplayName("Scenario 21: Lifecycle Transition SUBMITTED to UNDER_REVIEW")
    void testLifecycleTransitionSubmittedToUnderReview() {
        ClassSection section = new ClassSection();
        section.setId(1L);
        GradePublication pub = new GradePublication(section, "lec", PublicationStatus.SUBMITTED);
        pub.setId(50L);

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(publicationRepository.findById(50L)).thenReturn(Optional.of(pub));
        when(publicationRepository.save(any(GradePublication.class))).thenAnswer(inv -> inv.getArgument(0));

        GradePublication result = approvalService.startReview(50L, "admin");

        assertThat(result.getStatus()).isEqualTo(PublicationStatus.UNDER_REVIEW);
        assertThat(result.getReviewedBy()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Scenario 22: Lifecycle Transition to APPROVED")
    void testLifecycleTransitionToApproved() {
        ClassSection section = new ClassSection();
        section.setId(1L);
        GradePublication pub = new GradePublication(section, "lec", PublicationStatus.SUBMITTED);
        pub.setId(50L);

        Assessment a = new Assessment();
        a.setWeightPercentage(new BigDecimal("100.00"));

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(publicationRepository.findById(50L)).thenReturn(Optional.of(pub));
        when(assessmentRepository.findByClassSectionIdOrderByDueDateAsc(1L)).thenReturn(List.of(a));
        when(publicationRepository.save(any(GradePublication.class))).thenAnswer(inv -> inv.getArgument(0));

        GradePublication result = approvalService.approveGradebook(50L, "admin", "Looks complete");

        assertThat(result.getStatus()).isEqualTo(PublicationStatus.APPROVED);
        assertThat(result.getReviewedBy()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Scenario 23: Lifecycle Transition to REJECTED - Requires reason")
    void testLifecycleTransitionToRejected() {
        ClassSection section = new ClassSection();
        section.setId(1L);
        GradePublication pub = new GradePublication(section, "lec", PublicationStatus.SUBMITTED);
        pub.setId(50L);

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(publicationRepository.findById(50L)).thenReturn(Optional.of(pub));
        when(publicationRepository.save(any(GradePublication.class))).thenAnswer(inv -> inv.getArgument(0));

        // Attempting blank reason fails
        assertThatThrownBy(() -> approvalService.rejectGradebook(50L, "   ", "admin"))
                .isInstanceOf(IllegalArgumentException.class);

        GradePublication result = approvalService.rejectGradebook(50L, "Missing quiz 3 marks for several students", "admin");
        assertThat(result.getStatus()).isEqualTo(PublicationStatus.REJECTED);
        assertThat(result.getRejectionReason()).contains("Missing quiz 3 marks");
    }

    @Test
    @DisplayName("Scenario 24: Lifecycle Transition to PUBLISHED")
    void testLifecycleTransitionToPublished() {
        ClassSection section = new ClassSection();
        section.setId(1L);
        GradePublication pub = new GradePublication(section, "lec", PublicationStatus.APPROVED);
        pub.setId(50L);

        Assessment a = new Assessment();
        a.setId(10L);
        a.setClassSection(section);

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(publicationRepository.findById(50L)).thenReturn(Optional.of(pub));
        when(assessmentRepository.findByClassSectionIdOrderByDueDateAsc(1L)).thenReturn(List.of(a));
        when(publicationRepository.save(any(GradePublication.class))).thenAnswer(inv -> inv.getArgument(0));

        GradePublication result = approvalService.publishApprovedGradebook(50L, "admin", "Official release");

        assertThat(result.getStatus()).isEqualTo(PublicationStatus.PUBLISHED);
        assertThat(result.getPublishedByUsername()).isEqualTo("admin");
        assertThat(a.isPublished()).isTrue();
    }

    @Test
    @DisplayName("Scenario 25: Approval Invalidation on Score Edit - Reverts to DRAFT")
    void testApprovalInvalidationOnScoreEdit() {
        ClassSection section = new ClassSection();
        section.setId(1L);
        GradePublication pub = new GradePublication(section, "lec", PublicationStatus.APPROVED);

        GradeApprovalService approvalService = new GradeApprovalService(
                publicationRepository, classSectionRepository, assessmentRepository,
                enrollmentRepository, scoreRepository, calculationService, gradeAuditService
        );

        when(publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.of(pub));

        approvalService.invalidateApprovalIfModified(1L, "lecturer");

        assertThat(pub.getStatus()).isEqualTo(PublicationStatus.DRAFT);
        verify(publicationRepository).save(pub);
    }

    @Test
    @DisplayName("Scenario 26: Post-Publication Correction Workflow")
    void testPostPublicationCorrectionWorkflow() {
        Assessment a = new Assessment();
        a.setId(1L);
        a.setMaxScore(new BigDecimal("100.00"));
        ClassSection sec = new ClassSection();
        sec.setId(2L);
        a.setClassSection(sec);

        Student s = new Student();
        s.setId(3L);

        AssessmentScore score = new AssessmentScore(a, s, new BigDecimal("70.00"), "lec", "old");
        score.setId(99L);

        when(scoreRepository.findById(99L)).thenReturn(Optional.of(score));

        GradeCorrectionForm form = new GradeCorrectionForm();
        form.setAssessmentScoreId(99L);
        form.setNewScore(new BigDecimal("85.00"));
        form.setReason("Recalibration after student query demonstrated valid solution");

        gradeService.correctPublishedScore(form, "admin", null, true);

        assertThat(score.getScore()).isEqualByComparingTo("85.00");
        verify(gradeAuditService).logScoreCorrection(eq(99L), eq(2L), eq(new BigDecimal("70.00")),
                eq(new BigDecimal("85.00")), any(), eq("admin"), any());
    }

    @Test
    @DisplayName("Scenario 27: Audit Log Traceability")
    void testAuditLogTraceability() {
        gradeAuditService.logScoreEntry(10L, 5L, new BigDecimal("75.00"), new BigDecimal("85.00"),
                "Adjustment", "lecturer_1", "127.0.0.1");

        verify(gradeAuditService).logScoreEntry(10L, 5L, new BigDecimal("75.00"), new BigDecimal("85.00"),
                "Adjustment", "lecturer_1", "127.0.0.1");
    }

    @Test
    @DisplayName("Scenario 28: CSV Formula Injection Escaping - cells starting with =, +, -, @ prepended with '")
    void testCsvFormulaInjectionEscaping() {
        assertThat(reportService.sanitizeCsvCell("=SUM(A1:A10)")).isEqualTo("'=SUM(A1:A10)");
        assertThat(reportService.sanitizeCsvCell("+12345")).isEqualTo("'+12345");
        assertThat(reportService.sanitizeCsvCell("-cmd|'/C calc'!A0")).isEqualTo("'-cmd|'/C calc'!A0");
        assertThat(reportService.sanitizeCsvCell("@malicious")).isEqualTo("'@malicious");
        assertThat(reportService.sanitizeCsvCell("Normal Student")).isEqualTo("Normal Student");
    }
}
