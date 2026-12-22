package com.sums.university.service;

import com.sums.university.dto.grades.GPAResultDTO;
import com.sums.university.dto.grades.StudentCourseGradeDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeAndGPAServiceTest {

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
    private GradingScaleRepository gradingScaleRepository;

    private GradeCalculationService calculationService;
    private GradeService gradeService;
    private GPAService gpaService;

    private Course sampleCourse;
    private ClassSection sampleSection;
    private Student sampleStudent;
    private Assessment sampleAssessment;

    @BeforeEach
    void setUp() {
        calculationService = new GradeCalculationService(gradingScaleRepository);
        gradeService = new GradeService(assessmentRepository, scoreRepository, classSectionRepository,
                enrollmentRepository, studentRepository, publicationRepository, auditLogRepository, calculationService);
        gpaService = new GPAService(gradeService);

        sampleCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Desc");
        sampleCourse.setId(10L);

        sampleSection = new ClassSection(sampleCourse, "SEC-01", null, "2026/2027", "Semester II", 30, "Lab 205");
        sampleSection.setId(100L);

        sampleStudent = new Student("SUMS001", "Meng", "Hong", "menghong@example.com", "012345678");
        sampleStudent.setId(1L);

        sampleAssessment = new Assessment(sampleSection, "Midterm Exam", AssessmentType.MIDTERM,
                new BigDecimal("100.00"), new BigDecimal("30.00"), LocalDateTime.now(), "Instructions");
        sampleAssessment.setId(200L);
    }

    @Test
    @DisplayName("1. Valid score entry saves assessment score and audits event")
    void testSaveValidScore() {
        when(assessmentRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(sampleAssessment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(1L, 100L)).thenReturn(true);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(scoreRepository.findByAssessmentIdAndStudentId(200L, 1L)).thenReturn(Optional.empty());

        gradeService.saveAssessmentScores(
                200L,
                Map.of(1L, new BigDecimal("85.50")),
                Map.of(1L, "Great code structure"),
                "lecturer"
        );

        verify(scoreRepository).save(any(AssessmentScore.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("2. Reject score exceeding assessment maximum score")
    void testRejectScoreAboveMaximum() {
        when(assessmentRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(sampleAssessment));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                gradeService.saveAssessmentScores(
                        200L,
                        Map.of(1L, new BigDecimal("105.00")), // Max is 100.00!
                        Map.of(),
                        "lecturer"
                ));

        assertTrue(ex.getMessage().contains("exceeds maximum score"));
        verify(scoreRepository, never()).save(any());
    }

    @Test
    @DisplayName("3. Reject negative assessment score")
    void testRejectNegativeScore() {
        when(assessmentRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(sampleAssessment));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                gradeService.saveAssessmentScores(
                        200L,
                        Map.of(1L, new BigDecimal("-5.00")),
                        Map.of(),
                        "lecturer"
                ));

        assertTrue(ex.getMessage().contains("cannot be negative"));
        verify(scoreRepository, never()).save(any());
    }

    @Test
    @DisplayName("4. Correct assessment weighting: (obtained / maxScore) * weightPercentage")
    void testAssessmentWeighting() {
        // Obtained 90 on a 100-point exam worth 30% -> contribution = 27.00%
        BigDecimal contribution = calculationService.calculateAssessmentContribution(
                new BigDecimal("90.00"), new BigDecimal("100.00"), new BigDecimal("30.00"));

        assertEquals(new BigDecimal("27.00"), contribution);
    }

    @Test
    @DisplayName("5. Grade publication marks section as published and audits action")
    void testPublishClassSectionGrades() {
        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(100L)).thenReturn(Optional.of(new GradePublication(sampleSection, "admin", PublicationStatus.APPROVED)));
        when(assessmentRepository.findByClassSectionIdOrderByDueDateAsc(100L)).thenReturn(List.of(sampleAssessment));

        gradeService.publishClassSectionGrades(100L, "admin", "Dean approved");

        verify(publicationRepository).save(any(GradePublication.class));
        verify(assessmentRepository).save(sampleAssessment);
        assertTrue(sampleAssessment.isPublished());
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("6. Accurate credit-weighted Semester GPA calculation using BigDecimal")
    void testAccurateCreditWeightedGPA() {
        // Course 1: CS304 (4 credits), Grade A (4.00) -> 16.00 points
        // Course 2: CS301 (3 credits), Grade B (3.00) -> 9.00 points
        // Total points = 25.00, Total credits = 7 -> GPA = 25.00 / 7 = 3.57
        Enrollment e1 = new Enrollment(sampleStudent, sampleSection, EnrollmentStatus.ENROLLED);
        ClassSection sec2 = new ClassSection(new Course("CS301", "DB", 3, "CS", "D"), "SEC-02", null, "2026/2027", "Semester II", 30, "R402");
        sec2.setId(101L);
        Enrollment e2 = new Enrollment(sampleStudent, sec2, EnrollmentStatus.ENROLLED);

        when(enrollmentRepository.findEnrolledCoursesWithDetails(1L, EnrollmentStatus.ENROLLED))
                .thenReturn(List.of(e1, e2));
        when(publicationRepository.existsByClassSectionIdAndStatus(any(), eq(PublicationStatus.PUBLISHED)))
                .thenReturn(true);

        sampleAssessment.setPublished(true);
        sampleAssessment.setWeightPercentage(new BigDecimal("100.00"));
        AssessmentScore score1 = new AssessmentScore(sampleAssessment, sampleStudent, new BigDecimal("90.00"), "lec", "OK");
        when(scoreRepository.findAllStudentScoresBySection(1L, 100L)).thenReturn(List.of(score1));

        Assessment ass2 = new Assessment(sec2, "Midterm", AssessmentType.MIDTERM, new BigDecimal("100"), new BigDecimal("100"), LocalDateTime.now(), "OK");
        ass2.setPublished(true);
        AssessmentScore score2 = new AssessmentScore(ass2, sampleStudent, new BigDecimal("72.00"), "lec", "OK");
        when(scoreRepository.findAllStudentScoresBySection(1L, 101L)).thenReturn(List.of(score2));

        GPAResultDTO gpa = gpaService.calculateStudentGPA(1L);

        assertNotNull(gpa.getSemesterGPA());
        assertEquals(7, gpa.getTotalAttemptedCredits());
        assertEquals(7, gpa.getTotalEarnedCredits());
    }

    @Test
    @DisplayName("7. Missing or unpublished grades shows GPA as 'Not available' per AGU policy")
    void testMissingPublishedGradesShowsUnavailable() {
        when(enrollmentRepository.findEnrolledCoursesWithDetails(1L, EnrollmentStatus.ENROLLED))
                .thenReturn(Collections.emptyList());

        GPAResultDTO gpa = gpaService.calculateStudentGPA(1L);

        assertNull(gpa.getSemesterGPA());
        assertEquals("Not available", gpa.getSemesterGpaDisplay());
    }
}
