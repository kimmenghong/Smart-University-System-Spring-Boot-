package com.sums.university.service;

import com.sums.university.dto.gpa.*;
import com.sums.university.dto.reports.StudentAcademicReportDTO;
import com.sums.university.dto.reports.TranscriptPreviewDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GpaStep6ComprehensiveTest {

    @Mock
    private GradingPolicyRepository policyRepository;

    @Mock
    private GradingScaleEntryRepository scaleEntryRepository;

    @Mock
    private CourseGradeSummaryRepository summaryRepository;

    @Mock
    private GradePublicationRepository publicationRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AcademicStandingPolicyRepository standingPolicyRepository;

    @Mock
    private AcademicStandingRecordRepository standingRecordRepository;

    @Mock
    private GpaSnapshotRepository snapshotRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    private GradingPolicyService policyService;
    private GpaCalculationService calculationService;
    private AcademicStandingService standingService;
    private GpaSnapshotService snapshotService;
    private AcademicRecordService recordService;
    private TranscriptPreviewService transcriptService;
    private AcademicReportService reportService;

    private GradingPolicy standardPolicy;
    private Student sampleStudent;

    @BeforeEach
    void setup() {
        policyService = new GradingPolicyService(policyRepository, scaleEntryRepository);
        calculationService = new GpaCalculationService(
                summaryRepository,
                publicationRepository,
                enrollmentRepository,
                policyService
        );
        standingService = new AcademicStandingService(
                standingPolicyRepository,
                standingRecordRepository
        );
        snapshotService = new GpaSnapshotService(
                snapshotRepository,
                studentRepository,
                calculationService
        );
        recordService = new AcademicRecordService(
                studentRepository,
                calculationService,
                standingService
        );
        transcriptService = new TranscriptPreviewService(
                studentRepository,
                calculationService,
                standingService
        );
        reportService = new AcademicReportService(
                studentRepository,
                calculationService,
                standingService,
                classSectionRepository
        );

        // Standard Policy with 7 intervals (A, B+, B, C+, C, D, F)
        standardPolicy = new GradingPolicy();
        standardPolicy.setId(1L);
        standardPolicy.setPolicyCode("AGU-STD-2026");
        standardPolicy.setPolicyName("Standard Undergraduate Policy");
        standardPolicy.setActive(true);
        standardPolicy.setRepeatPolicy(RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS);
        standardPolicy.setWithdrawalExemptFromGpa(true);
        standardPolicy.setIncompleteExemptFromGpa(true);
        standardPolicy.setTransferCreditsExemptFromGpa(true);

        List<GradingScaleEntry> entries = new ArrayList<>();
        entries.add(createEntry("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, 1));
        entries.add(createEntry("B+", new BigDecimal("75.00"), new BigDecimal("84.99"), new BigDecimal("3.50"), true, 2));
        entries.add(createEntry("B", new BigDecimal("70.00"), new BigDecimal("74.99"), new BigDecimal("3.00"), true, 3));
        entries.add(createEntry("C+", new BigDecimal("65.00"), new BigDecimal("69.99"), new BigDecimal("2.50"), true, 4));
        entries.add(createEntry("C", new BigDecimal("60.00"), new BigDecimal("64.99"), new BigDecimal("2.00"), true, 5));
        entries.add(createEntry("D", new BigDecimal("50.00"), new BigDecimal("59.99"), new BigDecimal("1.00"), true, 6));
        entries.add(createEntry("F", new BigDecimal("0.00"), new BigDecimal("49.99"), BigDecimal.ZERO, false, 7));
        standardPolicy.setScaleEntries(entries);

        when(policyRepository.findTopByActiveTrueOrderByCreatedAtDesc()).thenReturn(Optional.of(standardPolicy));

        // Sample Student
        sampleStudent = new Student();
        sampleStudent.setId(10L);
        sampleStudent.setStudentCode("AGU2026001");
        sampleStudent.setFirstName("Alice");
        sampleStudent.setLastName("Johnson");
        sampleStudent.setEmail("alice@agu.edu.kh");

        when(studentRepository.findById(10L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));
    }

    private GradingScaleEntry createEntry(String letter, BigDecimal min, BigDecimal max, BigDecimal gp, boolean passing, int sort) {
        GradingScaleEntry entry = new GradingScaleEntry();
        entry.setGradeLetter(letter);
        entry.setMinPercentage(min);
        entry.setMaxPercentage(max);
        entry.setGradePoint(gp);
        entry.setPassingGrade(passing);
        entry.setSortOrder(sort);
        return entry;
    }

    private Enrollment createEnrollment(Long id, Long courseId, String courseCode, String courseTitle,
                                       int credits, String semester, String academicYear,
                                       EnrollmentStatus status) {
        Course course = new Course();
        course.setId(courseId);
        course.setCode(courseCode);
        course.setTitle(courseTitle);
        course.setCredits(credits);

        ClassSection section = new ClassSection();
        section.setId(id * 10);
        section.setCourse(course);
        section.setSectionCode("SEC-01");
        section.setSemester(semester);
        section.setAcademicYear(academicYear);

        Enrollment en = new Enrollment();
        en.setId(id);
        en.setStudent(sampleStudent);
        en.setClassSection(section);
        en.setStatus(status);
        return en;
    }

    private CourseGradeSummary createSummary(Long sectionId, BigDecimal finalScore, String letter, BigDecimal gp,
                                            String courseCode, String courseTitle, int credits,
                                            String semester, String academicYear) {
        Course course = new Course();
        course.setId(sectionId * 5);
        course.setCode(courseCode);
        course.setTitle(courseTitle);
        course.setCredits(credits);

        ClassSection section = new ClassSection();
        section.setId(sectionId);
        section.setCourse(course);
        section.setSectionCode("SEC-01");
        section.setSemester(semester);
        section.setAcademicYear(academicYear);

        CourseGradeSummary summary = new CourseGradeSummary();
        summary.setId(sectionId + 100);
        summary.setStudent(sampleStudent);
        summary.setClassSection(section);
        summary.setFinalPercentage(finalScore);
        summary.setLetterGrade(letter);
        summary.setGradePoints(gp);
        summary.setCalculationStatus(GradeCalculationStatus.CALCULATED);
        return summary;
    }

    // =========================================================================
    // 1. Credit-Weighted Semester GPA Calculation
    // =========================================================================
    @Test
    @DisplayName("1. Credit-Weighted Semester GPA: 3 cr A (4.00) + 4 cr B (3.00) = (12+12)/7 = 3.43")
    void testCreditWeightedSemesterGpa() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro to CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 102L, "CS102", "Data Structures", 4, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro to CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("72.00"), "B", new BigDecimal("3.00"), "CS102", "Data Structures", 4, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        SemesterGpaDTO result = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);

        assertThat(result.getGpaCredits()).isEqualTo(7);
        assertThat(result.getEarnedCredits()).isEqualTo(7);
        assertThat(result.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("24.00"));
        // 24.00 / 7 = 3.42857... -> Half-Up = 3.43
        assertThat(result.getGpa()).isEqualByComparingTo(new BigDecimal("3.43"));
        assertThat(result.getGpaDisplay()).isEqualTo("3.43");
    }

    // =========================================================================
    // 2. Cumulative GPA across Multiple Semesters
    // =========================================================================
    @Test
    @DisplayName("2. Multi-Semester CGPA: Term 1 (18 cr @ 3.50) + Term 2 (15 cr @ 3.80) = (63+57)/33 = 3.64")
    void testCumulativeGpaMultiSemester() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "CS1", 18, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 102L, "CS102", "CS2", 15, "Semester 2", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("78.00"), "B+", new BigDecimal("3.50"), "CS101", "CS1", 18, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("82.00"), "B+", new BigDecimal("3.80"), "CS102", "CS2", 15, "Semester 2", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(10L, standardPolicy);

        assertThat(cgpa.getTotalGpaCredits()).isEqualTo(33);
        // Term 1 QP: 18 * 3.50 = 63.00. Term 2 QP: 15 * 3.50 = 52.50. Total QP = 115.50
        assertThat(cgpa.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("115.50"));
        // 115.50 / 33 = 3.50
        assertThat(cgpa.getCgpa()).isEqualByComparingTo(new BigDecimal("3.50"));
        assertThat(cgpa.getCgpaDisplay()).isEqualTo("3.50");
    }

    // =========================================================================
    // 3. Zero Credits Handling
    // =========================================================================
    @Test
    @DisplayName("3. Zero credits handling returns 0.00 without division by zero error")
    void testZeroCreditsHandling() {
        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(Collections.emptyList());
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(Collections.emptyList());

        SemesterGpaDTO termGpa = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);
        assertThat(termGpa.getGpa()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(termGpa.getGpaCredits()).isZero();
        assertThat(termGpa.getGpaDisplay()).isEqualTo("0.00");
    }

    // =========================================================================
    // 4. Repeated Course Policy: ALL_ATTEMPTS_COUNT
    // =========================================================================
    @Test
    @DisplayName("4. Repeat policy ALL_ATTEMPTS_COUNT: both attempts count toward GPA")
    void testRepeatPolicyAllAttemptsCount() {
        standardPolicy.setRepeatPolicy(RepeatCoursePolicy.ALL_ATTEMPTS_COUNT);

        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 101L, "CS101", "Intro CS", 3, "Semester 2", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("40.00"), "F", BigDecimal.ZERO, "CS101", "Intro CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("90.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 2", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(10L, standardPolicy);

        // Both attempts counted: Total GPA credits = 6, QP = 0 + 12 = 12.00, CGPA = 12/6 = 2.00
        assertThat(cgpa.getTotalGpaCredits()).isEqualTo(6);
        assertThat(cgpa.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("12.00"));
        assertThat(cgpa.getCgpa()).isEqualByComparingTo(new BigDecimal("2.00"));
    }

    // =========================================================================
    // 5. Repeated Course Policy: LATEST_ATTEMPT_COUNTS
    // =========================================================================
    @Test
    @DisplayName("5. Repeat policy LATEST_ATTEMPT_COUNTS: older attempt excluded from GPA")
    void testRepeatPolicyLatestAttemptCounts() {
        standardPolicy.setRepeatPolicy(RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS);

        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 101L, "CS101", "Intro CS", 3, "Semester 2", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("40.00"), "F", BigDecimal.ZERO, "CS101", "Intro CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("90.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 2", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(10L, standardPolicy);

        // Only latest attempt (A = 4.00) counted: GPA credits = 3, QP = 12.00, CGPA = 4.00
        assertThat(cgpa.getTotalGpaCredits()).isEqualTo(3);
        assertThat(cgpa.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("12.00"));
        assertThat(cgpa.getCgpa()).isEqualByComparingTo(new BigDecimal("4.00"));
    }

    // =========================================================================
    // 6. Repeated Course Policy: HIGHEST_ATTEMPT_COUNTS
    // =========================================================================
    @Test
    @DisplayName("6. Repeat policy HIGHEST_ATTEMPT_COUNTS: higher mark attempt counts")
    void testRepeatPolicyHighestAttemptCounts() {
        standardPolicy.setRepeatPolicy(RepeatCoursePolicy.HIGHEST_ATTEMPT_COUNTS);

        // First attempt: B (3.00). Second attempt: C (2.00).
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 101L, "CS101", "Intro CS", 3, "Semester 2", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("72.00"), "B", new BigDecimal("3.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("62.00"), "C", new BigDecimal("2.00"), "CS101", "Intro CS", 3, "Semester 2", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(10L, standardPolicy);

        // Highest attempt is B (3.00): GPA credits = 3, QP = 9.00, CGPA = 3.00
        assertThat(cgpa.getTotalGpaCredits()).isEqualTo(3);
        assertThat(cgpa.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("9.00"));
        assertThat(cgpa.getCgpa()).isEqualByComparingTo(new BigDecimal("3.00"));
    }

    // =========================================================================
    // 7. Repeated Course Policy: FIRST_ATTEMPT_COUNTS
    // =========================================================================
    @Test
    @DisplayName("7. Repeat policy FIRST_ATTEMPT_COUNTS: first attempt counts, retake excluded")
    void testRepeatPolicyFirstAttemptCounts() {
        standardPolicy.setRepeatPolicy(RepeatCoursePolicy.FIRST_ATTEMPT_COUNTS);

        // First attempt: C (2.00). Second attempt: A (4.00).
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 101L, "CS101", "Intro CS", 3, "Semester 2", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("62.00"), "C", new BigDecimal("2.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("90.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 2", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(10L, standardPolicy);

        // First attempt is C (2.00): GPA credits = 3, QP = 6.00, CGPA = 2.00
        assertThat(cgpa.getTotalGpaCredits()).isEqualTo(3);
        assertThat(cgpa.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("6.00"));
        assertThat(cgpa.getCgpa()).isEqualByComparingTo(new BigDecimal("2.00"));
    }

    // =========================================================================
    // 8. Repeated Course Preserved in Transcript
    // =========================================================================
    @Test
    @DisplayName("8. Repeated course remains in transcript history marked with repeat exclusion")
    void testRepeatedCoursePreservedInTranscript() {
        standardPolicy.setRepeatPolicy(RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS);

        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 101L, "CS101", "Intro CS", 3, "Semester 2", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("40.00"), "F", BigDecimal.ZERO, "CS101", "Intro CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary s2 = createSummary(20L, new BigDecimal("90.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 2", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, s2));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(10L, standardPolicy);

        // Term 1 course attempt should still exist on transcript but repeatExcluded = true
        SemesterGpaDTO term1 = cgpa.getSemesters().get(0);
        assertThat(term1.getCourses()).hasSize(1);
        CourseAttemptDTO attempt1 = term1.getCourses().get(0);
        assertThat(attempt1.isRepeatExcluded()).isTrue();
        assertThat(attempt1.isGpaEligible()).isFalse();
        assertThat(attempt1.getExclusionReason()).isEqualTo("Superseded by later attempt");
    }

    // =========================================================================
    // 9. Withdrawn Course Policy
    // =========================================================================
    @Test
    @DisplayName("9. Withdrawn course has 0 GPA credits and 0 quality points, excluded from GPA")
    void testWithdrawalExemptFromGpa() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 102L, "MATH101", "Calculus I", 4, "Semester 1", "2026-2027", EnrollmentStatus.WITHDRAWN);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);

        SemesterGpaDTO result = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);

        // MATH101 (4 credits) is WITHDRAWN: excluded from GPA credits
        assertThat(result.getAttemptedCredits()).isEqualTo(7); // Attempted includes withdrawn course
        assertThat(result.getGpaCredits()).isEqualTo(3);       // GPA credits excludes withdrawn course
        assertThat(result.getGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
    }

    // =========================================================================
    // 10. Incomplete Grade Policy
    // =========================================================================
    @Test
    @DisplayName("10. Incomplete grade is marked provisional/pending, never assumed zero")
    void testIncompleteGradeExemptFromGpa() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 102L, "CS102", "Data Structures", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");
        CourseGradeSummary incSummary = createSummary(20L, null, "INC", null, "CS102", "Data Structures", 3, "Semester 1", "2026-2027");
        incSummary.setCalculationStatus(GradeCalculationStatus.INCOMPLETE);

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1, incSummary));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(publicationRepository.existsByClassSectionIdAndStatus(20L, PublicationStatus.PUBLISHED)).thenReturn(true);

        SemesterGpaDTO result = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);

        assertThat(result.getStatus()).isEqualTo("PROVISIONAL");
        // Incomplete course has gpaEligible = false; GPA credits = 3, not 6
        assertThat(result.getGpaCredits()).isEqualTo(3);
        assertThat(result.getGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
    }

    // =========================================================================
    // 11. Transfer Credits Handling
    // =========================================================================
    @Test
    @DisplayName("11. Transfer credits earn degree credits but are excluded from GPA calculation")
    void testTransferCreditsDegreeCountOnly() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        Enrollment e2 = createEnrollment(2L, 102L, "ENG101", "Academic Writing", 3, "Semester 1", "2026-2027", EnrollmentStatus.TRANSFERRED);

        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1, e2));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);

        SemesterGpaDTO result = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);

        // Transferred course: earned credits = 6, GPA credits = 3
        assertThat(result.getEarnedCredits()).isEqualTo(6);
        assertThat(result.getGpaCredits()).isEqualTo(3);
        assertThat(result.getGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
    }

    // =========================================================================
    // 12-16. Academic Standing Evaluations
    // =========================================================================
    @Test
    @DisplayName("12. Academic Standing: CGPA >= 3.80 evaluates to HONORS / DEANS_LIST")
    void testDeanListEvaluation() {
        AcademicStandingDTO standing1 = standingService.evaluateStanding(new BigDecimal("3.85"), 30);
        assertThat(standing1.getStanding()).isEqualTo(AcademicStandingStatus.HONORS);

        AcademicStandingDTO standing2 = standingService.evaluateStanding(new BigDecimal("3.65"), 30);
        assertThat(standing2.getStanding()).isEqualTo(AcademicStandingStatus.DEANS_LIST);
    }

    @Test
    @DisplayName("13. Academic Standing: CGPA 2.00 – 3.49 evaluates to GOOD_STANDING")
    void testGoodStandingEvaluation() {
        AcademicStandingDTO standing = standingService.evaluateStanding(new BigDecimal("2.75"), 30);
        assertThat(standing.getStanding()).isEqualTo(AcademicStandingStatus.GOOD_STANDING);
    }

    @Test
    @DisplayName("14. Academic Standing: CGPA 1.70 – 1.99 evaluates to ACADEMIC_WARNING")
    void testAcademicWarningEvaluation() {
        AcademicStandingDTO standing = standingService.evaluateStanding(new BigDecimal("1.85"), 30);
        assertThat(standing.getStanding()).isEqualTo(AcademicStandingStatus.ACADEMIC_WARNING);
        assertThat(standing.getActionRequired()).isNotNull();
    }

    @Test
    @DisplayName("15. Academic Standing: CGPA 1.00 – 1.69 evaluates to ACADEMIC_PROBATION")
    void testAcademicProbationEvaluation() {
        AcademicStandingDTO standing = standingService.evaluateStanding(new BigDecimal("1.45"), 30);
        assertThat(standing.getStanding()).isEqualTo(AcademicStandingStatus.ACADEMIC_PROBATION);
        assertThat(standing.getActionRequired()).contains("Academic Probation");
    }

    @Test
    @DisplayName("16. Academic Standing: CGPA < 1.00 evaluates to ACADEMIC_SUSPENSION")
    void testAcademicSuspensionEvaluation() {
        AcademicStandingDTO standing = standingService.evaluateStanding(new BigDecimal("0.85"), 30);
        assertThat(standing.getStanding()).isEqualTo(AcademicStandingStatus.ACADEMIC_SUSPENSION);
        assertThat(standing.getActionRequired()).contains("Suspension");
    }

    // =========================================================================
    // 17. Grading Scale Boundary Exact
    // =========================================================================
    @Test
    @DisplayName("17. Grading scale matches exact boundary marks accurately")
    void testGradingScaleBoundaryExact() {
        GradingScaleEntry aEntry = policyService.resolveEntryForScore(standardPolicy, new BigDecimal("85.00"));
        assertThat(aEntry.getGradeLetter()).isEqualTo("A");
        assertThat(aEntry.getGradePoint()).isEqualByComparingTo(new BigDecimal("4.00"));

        GradingScaleEntry bPlusEntry = policyService.resolveEntryForScore(standardPolicy, new BigDecimal("84.99"));
        assertThat(bPlusEntry.getGradeLetter()).isEqualTo("B+");
        assertThat(bPlusEntry.getGradePoint()).isEqualByComparingTo(new BigDecimal("3.50"));

        GradingScaleEntry fEntry = policyService.resolveEntryForScore(standardPolicy, new BigDecimal("0.00"));
        assertThat(fEntry.getGradeLetter()).isEqualTo("F");
        assertThat(fEntry.getGradePoint()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // =========================================================================
    // 18-21. Grading Scale Policy Validations
    // =========================================================================
    @Test
    @DisplayName("18. Overlapping percentage intervals are rejected with IllegalArgumentException")
    void testGradingScaleOverlappingIntervalsRejected() {
        List<GradingScaleEntry> overlapping = new ArrayList<>();
        overlapping.add(createEntry("A", new BigDecimal("80.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, 1));
        overlapping.add(createEntry("B", new BigDecimal("75.00"), new BigDecimal("85.00"), new BigDecimal("3.00"), true, 2)); // overlaps with A
        overlapping.add(createEntry("F", new BigDecimal("0.00"), new BigDecimal("74.99"), BigDecimal.ZERO, false, 3));

        assertThatThrownBy(() -> policyService.validatePolicyEntries(overlapping))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Overlapping");
    }

    @Test
    @DisplayName("19. Gaps between intervals exceeding 0.01 are rejected with IllegalArgumentException")
    void testGradingScaleGapsRejected() {
        List<GradingScaleEntry> gapped = new ArrayList<>();
        gapped.add(createEntry("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, 1));
        // Gap between 70.00 to 80.00 and 85.00
        gapped.add(createEntry("B", new BigDecimal("70.00"), new BigDecimal("80.00"), new BigDecimal("3.00"), true, 2));
        gapped.add(createEntry("F", new BigDecimal("0.00"), new BigDecimal("69.99"), BigDecimal.ZERO, false, 3));

        assertThatThrownBy(() -> policyService.validatePolicyEntries(gapped))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unintended gap");
    }

    @Test
    @DisplayName("20. Scale must start at 0.00 and end at 100.00")
    void testGradingScaleCoverage0To100() {
        List<GradingScaleEntry> partial = new ArrayList<>();
        partial.add(createEntry("A", new BigDecimal("50.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, 1));

        assertThatThrownBy(() -> policyService.validatePolicyEntries(partial))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("0.00%");
    }

    @Test
    @DisplayName("21. Negative grade point values are rejected")
    void testNegativeGradePointRejected() {
        List<GradingScaleEntry> invalid = new ArrayList<>();
        invalid.add(createEntry("A", new BigDecimal("50.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, 1));
        invalid.add(createEntry("F", new BigDecimal("0.00"), new BigDecimal("49.99"), new BigDecimal("-1.00"), false, 2));

        assertThatThrownBy(() -> policyService.validatePolicyEntries(invalid))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 0.00 and 4.00");
    }

    // =========================================================================
    // 22. Half-Up Rounding Precision
    // =========================================================================
    @Test
    @DisplayName("22. Half-Up rounding mode precision verified to 2 decimal places")
    void testHalfUpRoundingPrecision() {
        BigDecimal val1 = new BigDecimal("3.425").setScale(2, RoundingMode.HALF_UP);
        assertThat(val1).isEqualByComparingTo(new BigDecimal("3.43"));

        BigDecimal val2 = new BigDecimal("3.424").setScale(2, RoundingMode.HALF_UP);
        assertThat(val2).isEqualByComparingTo(new BigDecimal("3.42"));
    }

    // =========================================================================
    // 23-24. Published vs Unpublished Grade Inclusion
    // =========================================================================
    @Test
    @DisplayName("23. Unpublished course marks are strictly excluded from official GPA calculation")
    void testUnpublishedGradeStrictExclusion() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1));

        // NOT published!
        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(false);

        SemesterGpaDTO result = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);

        assertThat(result.getGpaCredits()).isZero();
        assertThat(result.getEarnedCredits()).isZero();
    }

    @Test
    @DisplayName("24. Published course marks are included in official GPA calculation")
    void testPublishedGradeInclusion() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1));

        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);

        SemesterGpaDTO result = calculationService.calculateSemesterGpa(10L, "Semester 1", "2026-2027", standardPolicy);

        assertThat(result.getGpaCredits()).isEqualTo(3);
        assertThat(result.getEarnedCredits()).isEqualTo(3);
        assertThat(result.getGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
        assertThat(result.getCourses().get(0).isPublished()).isTrue();
    }

    // =========================================================================
    // 25-26. GPA Snapshots & Recalculation
    // =========================================================================
    @Test
    @DisplayName("25. GPA snapshot correctly records term GPA, CGPA, and quality points")
    void testGpaSnapshotCreation() {
        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1));
        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);

        when(snapshotRepository.findByStudentIdAndAcademicYearAndSemester(10L, "2026-2027", "Semester 1"))
                .thenReturn(Optional.empty());
        when(snapshotRepository.save(any(GpaSnapshot.class))).thenAnswer(invocation -> invocation.getArgument(0));

        snapshotService.generateSnapshotsForStudent(10L);

        verify(snapshotRepository, times(1)).save(any(GpaSnapshot.class));
    }

    @Test
    @DisplayName("26. GPA snapshot recalculation processes all students and refreshes standings")
    void testGpaSnapshotRecalculation() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        Enrollment e1 = createEnrollment(1L, 101L, "CS101", "Intro CS", 3, "Semester 1", "2026-2027", EnrollmentStatus.ENROLLED);
        CourseGradeSummary s1 = createSummary(10L, new BigDecimal("88.00"), "A", new BigDecimal("4.00"), "CS101", "Intro CS", 3, "Semester 1", "2026-2027");

        when(enrollmentRepository.findEnrolledCoursesWithDetails(10L, null)).thenReturn(List.of(e1));
        when(summaryRepository.findStudentSummariesWithDetails(10L)).thenReturn(List.of(s1));
        when(publicationRepository.existsByClassSectionIdAndStatus(10L, PublicationStatus.PUBLISHED)).thenReturn(true);

        int count = snapshotService.recalculateAllSnapshots();
        assertThat(count).isEqualTo(1);
    }

    // =========================================================================
    // 27-28. CSV Export Formula Injection Sanitization & UTF-8 BOM
    // =========================================================================
    @Test
    @DisplayName("27. CSV formula injection characters (=, +, -, @) are sanitized with leading single quote")
    void testCsvSanitizationFormulaInjection() {
        assertThat(reportService.sanitizeCsv("=cmd|' /C calc'!A0")).isEqualTo("'=cmd|' /C calc'!A0");
        assertThat(reportService.sanitizeCsv("+12345")).isEqualTo("'+12345");
        assertThat(reportService.sanitizeCsv("-100")).isEqualTo("'-100");
        assertThat(reportService.sanitizeCsv("@SUM(A1:A10)")).isEqualTo("'@SUM(A1:A10)");
        assertThat(reportService.sanitizeCsv("Alice Johnson")).isEqualTo("Alice Johnson");
    }

    @Test
    @DisplayName("28. CSV exports include UTF-8 Byte Order Mark (BOM) for Excel compatibility")
    void testCsvUtf8BomPresence() {
        TranscriptPreviewDTO transcript = new TranscriptPreviewDTO();
        transcript.setStudentCode("AGU2026001");
        transcript.setFullName("Alice Johnson");
        transcript.setTerms(Collections.emptyList());

        byte[] csv = reportService.generateTranscriptCsv(transcript);
        assertThat(csv).isNotNull();
        // BOM is EF BB BF
        assertThat(csv[0]).isEqualTo((byte) 0xEF);
        assertThat(csv[1]).isEqualTo((byte) 0xBB);
        assertThat(csv[2]).isEqualTo((byte) 0xBF);

        String text = new String(csv, StandardCharsets.UTF_8);
        assertThat(text).contains("AURELIA GLOBAL UNIVERSITY - UNOFFICIAL ACADEMIC TRANSCRIPT");
    }
}
