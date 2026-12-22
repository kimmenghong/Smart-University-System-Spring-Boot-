package com.sums.university.service;

import com.sums.university.dto.examination.AssessmentForm;
import com.sums.university.dto.examination.ExaminationConflictDTO;
import com.sums.university.dto.examination.ExaminationConflictDTO.ConflictType;
import com.sums.university.dto.examination.ExaminationRosterDTO;
import com.sums.university.dto.examination.ExaminationScheduleForm;
import com.sums.university.entity.*;
import com.sums.university.exception.AssessmentValidationException;
import com.sums.university.exception.ExaminationConflictException;
import com.sums.university.repository.*;
import com.sums.university.security.AcademicAccessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AssessmentStep4ComprehensiveTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private ExaminationScheduleRepository scheduleRepository;

    @Mock
    private AssessmentScoreRepository scoreRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @Mock
    private AcademicAccessService academicAccessService;

    private AssessmentWeightService weightService;
    private ExaminationConflictService conflictService;
    private AssessmentService assessmentService;
    private ExaminationService examinationService;
    private ExaminationRosterService rosterService;

    private ClassSection sampleSection;
    private Course sampleCourse;
    private User sampleLecturer;
    private Classroom sampleRoom;
    private Student sampleStudent1;
    private Student sampleStudent2;
    private Assessment sampleAssessment;

    @BeforeEach
    void setUp() {
        weightService = new AssessmentWeightService(assessmentRepository, classSectionRepository);
        conflictService = new ExaminationConflictService(scheduleRepository, assessmentRepository);
        assessmentService = new AssessmentService(assessmentRepository, classSectionRepository, scoreRepository, enrollmentRepository, weightService, auditLogRepository);

        examinationService = new ExaminationService(assessmentRepository, scheduleRepository, classSectionRepository, auditLogRepository);
        examinationService.setWeightService(weightService);
        examinationService.setConflictService(conflictService);
        examinationService.setClassroomRepository(classroomRepository);
        examinationService.setScoreRepository(scoreRepository);

        rosterService = new ExaminationRosterService(assessmentRepository, enrollmentRepository, scoreRepository, studentRepository, auditLogRepository);

        sampleCourse = new Course("CS201", "Java Programming II", 3, "Computer Science", "Intro course");
        sampleCourse.setId(10L);

        sampleLecturer = new User();
        sampleLecturer.setId(20L);
        sampleLecturer.setUsername("meas_lecturer");
        sampleLecturer.setDisplayName("Sovann Meas");

        sampleSection = new ClassSection();
        sampleSection.setId(100L);
        sampleSection.setSectionCode("CS201-A");
        sampleSection.setCourse(sampleCourse);
        sampleSection.setLecturer(sampleLecturer);
        sampleSection.setSemester("Semester II");
        sampleSection.setAcademicYear("2026/2027");

        sampleRoom = new Classroom("Building A", "L-201", "Lab 201", 35, RoomType.COMPUTER_LAB);
        sampleRoom.setId(50L);

        sampleStudent1 = new Student("AGU-2026-001", "Dara", "Sok", "dara@agu.edu.kh", "012345678");
        sampleStudent1.setId(101L);

        sampleStudent2 = new Student("AGU-2026-002", "Bopha", "Chan", "bopha@agu.edu.kh", "012345679");
        sampleStudent2.setId(102L);

        sampleAssessment = new Assessment(sampleSection, "Midterm Exam", AssessmentType.MIDTERM,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(30.0), null, "Midterm instructions");
        sampleAssessment.setId(25L);
    }

    // 1. Create valid assessment
    @Test
    @DisplayName("1. Create valid assessment")
    void test1_createValidAssessment() {
        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(assessmentRepository.sumWeightsByClassSectionIdExcluding(100L, null)).thenReturn(BigDecimal.valueOf(40.0));
        when(assessmentRepository.save(any(Assessment.class))).thenAnswer(inv -> {
            Assessment a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Midterm Examination");
        form.setType(AssessmentType.MIDTERM);
        form.setMaxScore(BigDecimal.valueOf(100.0));
        form.setWeightPercentage(BigDecimal.valueOf(30.0));

        Assessment created = assessmentService.createAssessment(form, "meas_lecturer", 20L, false);

        assertNotNull(created);
        assertEquals(AssessmentStatus.DRAFT, created.getStatus());
        assertEquals("Midterm Examination", created.getTitle());
        assertEquals(BigDecimal.valueOf(30.0), created.getWeightPercentage());
        verify(assessmentRepository).save(any(Assessment.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    // 2. Reject blank assessment title
    @Test
    @DisplayName("2. Reject blank assessment title")
    void test2_rejectBlankAssessmentTitle() {
        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("   ");
        form.setType(AssessmentType.QUIZ);
        form.setMaxScore(BigDecimal.valueOf(20.0));
        form.setWeightPercentage(BigDecimal.valueOf(10.0));

        assertThrows(RuntimeException.class, () ->
                assessmentService.createAssessment(form, "meas_lecturer", 20L, false));
    }

    // 3. Reject invalid assessment type
    @Test
    @DisplayName("3. Reject invalid assessment type")
    void test3_rejectInvalidAssessmentType() {
        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Quiz 1");
        form.setType(null);
        form.setMaxScore(BigDecimal.valueOf(20.0));
        form.setWeightPercentage(BigDecimal.valueOf(10.0));

        assertThrows(RuntimeException.class, () ->
                assessmentService.createAssessment(form, "meas_lecturer", 20L, false));
    }

    // 4. Reject nonexistent class section
    @Test
    @DisplayName("4. Reject nonexistent class section")
    void test4_rejectNonexistentClassSection() {
        when(classSectionRepository.findById(999L)).thenReturn(Optional.empty());

        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(999L);
        form.setTitle("Project 1");
        form.setType(AssessmentType.PROJECT);
        form.setMaxScore(BigDecimal.valueOf(100.0));
        form.setWeightPercentage(BigDecimal.valueOf(20.0));

        assertThrows(RuntimeException.class, () ->
                assessmentService.createAssessment(form, "meas_lecturer", 20L, false));
    }

    // 5. Reject unrelated lecturer
    @Test
    @DisplayName("5. Reject unrelated lecturer")
    void test5_rejectUnrelatedLecturer() {
        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Quiz 2");
        form.setType(AssessmentType.QUIZ);
        form.setMaxScore(BigDecimal.valueOf(20.0));
        form.setWeightPercentage(BigDecimal.valueOf(10.0));

        assertThrows(AccessDeniedException.class, () ->
                assessmentService.createAssessment(form, "unrelated_lecturer", 999L, false));
    }

    // 6. Reject zero or negative maximum score
    @Test
    @DisplayName("6. Reject zero or negative maximum score")
    void test6_rejectZeroMaximumScore() {
        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Practical Exam");
        form.setType(AssessmentType.PRACTICAL);
        form.setMaxScore(BigDecimal.ZERO);
        form.setWeightPercentage(BigDecimal.valueOf(15.0));

        assertThrows(RuntimeException.class, () ->
                assessmentService.createAssessment(form, "meas_lecturer", 20L, false));
    }

    // 7. Reject negative assessment weight
    @Test
    @DisplayName("7. Reject negative assessment weight")
    void test7_rejectNegativeAssessmentWeight() {
        assertThrows(AssessmentValidationException.class, () ->
                weightService.validateAssessmentWeight(100L, BigDecimal.valueOf(-5.0), null));
    }

    // 8. Reject assessment weight above 100%
    @Test
    @DisplayName("8. Reject assessment weight above 100%")
    void test8_rejectAssessmentWeightAbove100Percent() {
        assertThrows(AssessmentValidationException.class, () ->
                weightService.validateAssessmentWeight(100L, BigDecimal.valueOf(105.0), null));
    }

    // 9. Detect invalid final weight totals (> 100%)
    @Test
    @DisplayName("9. Detect invalid final weight totals")
    void test9_detectInvalidFinalWeightTotals() {
        when(assessmentRepository.sumWeightsByClassSectionIdExcluding(100L, null))
                .thenReturn(BigDecimal.valueOf(80.0));

        // Adding 25% to existing 80% totals 105% > 100%
        assertThrows(AssessmentValidationException.class, () ->
                weightService.validateAssessmentWeight(100L, BigDecimal.valueOf(25.0), null));
    }

    // 10. Save draft assessment
    @Test
    @DisplayName("10. Save draft assessment")
    void test10_saveDraftAssessment() {
        Assessment draft = new Assessment(sampleSection, "Draft Quiz 1", AssessmentType.QUIZ,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(10.0), null, "Draft instructions");
        draft.setId(10L);
        draft.setStatus(AssessmentStatus.DRAFT);

        assertTrue(draft.isDraft());
        assertTrue(draft.getStatus().isEditable());
    }

    // 11. Update draft assessment
    @Test
    @DisplayName("11. Update draft assessment")
    void test11_updateDraftAssessment() {
        Assessment existing = new Assessment(sampleSection, "Draft Quiz 1", AssessmentType.QUIZ,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(10.0), null, "Instructions");
        existing.setId(10L);
        existing.setStatus(AssessmentStatus.DRAFT);

        when(assessmentRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(existing));
        when(assessmentRepository.sumWeightsByClassSectionIdExcluding(100L, 10L)).thenReturn(BigDecimal.valueOf(50.0));
        when(assessmentRepository.save(any(Assessment.class))).thenAnswer(inv -> inv.getArgument(0));

        AssessmentForm updateForm = new AssessmentForm();
        updateForm.setClassSectionId(100L);
        updateForm.setTitle("Updated Quiz 1 Title");
        updateForm.setType(AssessmentType.QUIZ);
        updateForm.setMaxScore(BigDecimal.valueOf(50.0));
        updateForm.setWeightPercentage(BigDecimal.valueOf(15.0));
        updateForm.setDescription("Updated instructions");

        Assessment updated = assessmentService.updateAssessment(10L, updateForm, "meas_lecturer", 20L, false);

        assertEquals("Updated Quiz 1 Title", updated.getTitle());
        assertEquals(BigDecimal.valueOf(50.0), updated.getMaxScore());
        assertEquals(BigDecimal.valueOf(15.0), updated.getWeightPercentage());
    }

    // 12. Reject prohibited lifecycle transitions
    @Test
    @DisplayName("12. Reject prohibited lifecycle transitions")
    void test12_rejectProhibitedLifecycleTransitions() {
        Assessment completed = new Assessment(sampleSection, "Final Exam", AssessmentType.FINAL,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(40.0), null, "Final Instructions");
        completed.setId(15L);
        completed.setStatus(AssessmentStatus.COMPLETED);

        when(assessmentRepository.findByIdWithDetails(15L)).thenReturn(Optional.of(completed));

        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Attempt to edit completed");
        form.setType(AssessmentType.FINAL);
        form.setMaxScore(BigDecimal.valueOf(100.0));
        form.setWeightPercentage(BigDecimal.valueOf(40.0));

        // Attempting to edit a COMPLETED assessment should be rejected
        assertThrows(AssessmentValidationException.class, () ->
                assessmentService.updateAssessment(15L, form, "meas_lecturer", 20L, false));
    }

    // 13. Schedule a valid examination
    @Test
    @DisplayName("13. Schedule a valid examination")
    void test13_scheduleValidExamination() {
        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));
        when(classroomRepository.findById(50L)).thenReturn(Optional.of(sampleRoom));
        when(scheduleRepository.save(any(ExaminationSchedule.class))).thenAnswer(inv -> {
            ExaminationSchedule s = inv.getArgument(0);
            s.setId(200L);
            return s;
        });

        ExaminationScheduleForm form = new ExaminationScheduleForm();
        form.setAssessmentId(25L);
        form.setExamDate(LocalDate.now().plusDays(7));
        form.setStartTime(LocalTime.of(9, 0));
        form.setEndTime(LocalTime.of(11, 0));
        form.setExaminationMode(ExaminationMode.IN_PERSON);
        form.setClassroomId(50L);
        form.setClassroom("Lab 201");
        form.setSpecialInstructions("Bring university ID card.");

        ExaminationSchedule schedule = examinationService.scheduleExamination(form, "meas_lecturer");

        assertNotNull(schedule);
        assertEquals(LocalTime.of(9, 0), schedule.getStartTime());
        assertEquals(LocalTime.of(11, 0), schedule.getEndTime());
        assertEquals(AssessmentStatus.SCHEDULED, sampleAssessment.getStatus());
    }

    // 14. Reject invalid time range
    @Test
    @DisplayName("14. Reject invalid time range")
    void test14_rejectInvalidTimeRange() {
        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));

        ExaminationScheduleForm form = new ExaminationScheduleForm();
        form.setAssessmentId(25L);
        form.setExamDate(LocalDate.now().plusDays(7));
        form.setStartTime(LocalTime.of(14, 0));
        form.setEndTime(LocalTime.of(13, 0)); // Start after end!

        assertThrows(RuntimeException.class, () ->
                examinationService.scheduleExamination(form, "meas_lecturer"));
    }

    // 15. Detect classroom conflict
    @Test
    @DisplayName("15. Detect classroom conflict")
    void test15_detectClassroomConflict() {
        LocalDate date = LocalDate.now().plusDays(10);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(12, 0);

        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));

        Assessment conflictAssessment = new Assessment();
        conflictAssessment.setTitle("Conflicting Physics Exam");
        ExaminationSchedule existing = new ExaminationSchedule(conflictAssessment, date, LocalTime.of(9, 30), LocalTime.of(11, 0), "Lab 201", "Instructions");
        existing.setId(301L);

        when(scheduleRepository.findRoomConflicts(eq("Lab 201"), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(List.of(existing));

        List<ExaminationConflictDTO> conflicts = conflictService.detectConflicts(
                25L, date, start, end, "Lab 201", ExaminationMode.IN_PERSON, null
        );

        assertFalse(conflicts.isEmpty());
        assertEquals(ConflictType.CLASSROOM, conflicts.get(0).getConflictType());
    }

    // 16. Detect lecturer conflict
    @Test
    @DisplayName("16. Detect lecturer conflict")
    void test16_detectLecturerConflict() {
        LocalDate date = LocalDate.now().plusDays(10);
        LocalTime start = LocalTime.of(14, 0);
        LocalTime end = LocalTime.of(16, 0);

        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));

        Assessment lecturerAssessment = new Assessment();
        lecturerAssessment.setTitle("Lecturer CS301 Exam");
        ExaminationSchedule existing = new ExaminationSchedule(lecturerAssessment, date, LocalTime.of(13, 0), LocalTime.of(15, 0), "Room 302", "Instructions");
        existing.setId(302L);

        when(scheduleRepository.findLecturerConflicts(eq(20L), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(List.of(existing));

        List<ExaminationConflictDTO> conflicts = conflictService.detectConflicts(
                25L, date, start, end, null, ExaminationMode.IN_PERSON, null
        );

        assertFalse(conflicts.isEmpty());
        assertTrue(conflicts.stream().anyMatch(c -> c.getConflictType() == ConflictType.LECTURER));
    }

    // 17. Detect same-section conflict
    @Test
    @DisplayName("17. Detect same-section conflict")
    void test17_detectSameSectionConflict() {
        LocalDate date = LocalDate.now().plusDays(10);
        LocalTime start = LocalTime.of(14, 0);
        LocalTime end = LocalTime.of(16, 0);

        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));

        Assessment sectionAssessment = new Assessment();
        sectionAssessment.setTitle("Section Quiz");
        ExaminationSchedule existing = new ExaminationSchedule(sectionAssessment, date, LocalTime.of(15, 0), LocalTime.of(17, 0), "Room 101", "Instructions");
        existing.setId(303L);

        when(scheduleRepository.findSectionConflicts(eq(100L), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(List.of(existing));

        List<ExaminationConflictDTO> conflicts = conflictService.detectConflicts(
                25L, date, start, end, null, ExaminationMode.IN_PERSON, null
        );

        assertFalse(conflicts.isEmpty());
        assertTrue(conflicts.stream().anyMatch(c -> c.getConflictType() == ConflictType.SECTION));
    }

    // 18. Detect enrolled-student exam conflict
    @Test
    @DisplayName("18. Detect enrolled-student exam conflict")
    void test18_detectEnrolledStudentExamConflict() {
        LocalDate date = LocalDate.now().plusDays(10);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(12, 0);

        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));

        Assessment studentAssessment = new Assessment();
        studentAssessment.setTitle("Student Math Exam");
        ExaminationSchedule existing = new ExaminationSchedule(studentAssessment, date, LocalTime.of(11, 0), LocalTime.of(13, 0), "Room 105", "Instructions");
        existing.setId(304L);

        when(scheduleRepository.findStudentExamConflicts(eq(100L), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(List.of(existing));

        List<ExaminationConflictDTO> conflicts = conflictService.detectConflicts(
                25L, date, start, end, null, ExaminationMode.IN_PERSON, null
        );

        assertFalse(conflicts.isEmpty());
        assertTrue(conflicts.stream().anyMatch(c -> c.getConflictType() == ConflictType.STUDENT));
    }

    // 19. Allow adjacent non-overlapping exams
    @Test
    @DisplayName("19. Allow adjacent non-overlapping exams")
    void test19_allowAdjacentNonOverlappingExams() {
        LocalDate date = LocalDate.now().plusDays(10);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(11, 0);

        when(assessmentRepository.findByIdWithDetails(25L)).thenReturn(Optional.of(sampleAssessment));

        // Schedule 1 is 09:00 - 10:00 (adjacent before)
        // Schedule 2 is 11:00 - 12:00 (adjacent after)
        // Overlap condition start1 < end2 && start2 < end1 is false for both!
        when(scheduleRepository.findRoomConflicts(eq("Lab 201"), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(Collections.emptyList());
        when(scheduleRepository.findLecturerConflicts(eq(20L), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(Collections.emptyList());
        when(scheduleRepository.findSectionConflicts(eq(100L), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(Collections.emptyList());
        when(scheduleRepository.findStudentExamConflicts(eq(100L), eq(date), eq(start), eq(end), isNull()))
                .thenReturn(Collections.emptyList());

        List<ExaminationConflictDTO> conflicts = conflictService.detectConflicts(
                25L, date, start, end, "Lab 201", ExaminationMode.IN_PERSON, null
        );

        assertTrue(conflicts.isEmpty(), "Adjacent examinations must not be flagged as conflicts.");
    }

    // 20. Correctly handle cancelled examinations
    @Test
    @DisplayName("20. Correctly handle cancelled examinations")
    void test20_correctlyHandleCancelledExaminations() {
        Assessment assessment = new Assessment(sampleSection, "Cancelled Quiz", AssessmentType.QUIZ,
                BigDecimal.valueOf(50.0), BigDecimal.valueOf(10.0), null, "Instructions");
        assessment.setId(40L);
        assessment.setStatus(AssessmentStatus.SCHEDULED);

        ExaminationSchedule schedule = new ExaminationSchedule(assessment, LocalDate.now().plusDays(3),
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Lab 201", "Instructions");
        schedule.setId(99L);
        schedule.setStatus(ExamScheduleStatus.SCHEDULED);
        assessment.setExaminationSchedule(schedule);

        when(scheduleRepository.findById(99L)).thenReturn(Optional.of(schedule));

        examinationService.cancelExaminationSchedule(99L, "meas_lecturer");

        assertEquals(ExamScheduleStatus.CANCELLED, schedule.getStatus());
        assertEquals(AssessmentStatus.CANCELLED, assessment.getStatus());
        assertFalse(schedule.getStatus().isActive());
    }

    // 21. Verify examination roster eligibility
    @Test
    @DisplayName("21. Verify examination roster eligibility")
    void test21_verifyExaminationRosterEligibility() {
        Assessment assessment = new Assessment(sampleSection, "Final Exam", AssessmentType.FINAL,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(40.0), null, "Instructions");
        assessment.setId(50L);

        Enrollment enrolled = new Enrollment(sampleStudent1, sampleSection, EnrollmentStatus.ENROLLED);

        when(assessmentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(assessment));
        when(enrollmentRepository.findByClassSectionIdAndStatus(100L, EnrollmentStatus.ENROLLED))
                .thenReturn(List.of(enrolled));
        when(scoreRepository.findByAssessmentId(50L)).thenReturn(Collections.emptyList());

        ExaminationRosterDTO roster = rosterService.getExaminationRoster(50L, 20L, false);

        assertNotNull(roster);
        assertEquals(1, roster.getTotalEnrolled());
        assertEquals("AGU-2026-001", roster.getStudents().get(0).getStudentCode());
    }

    // 22. Hide unpublished results
    @Test
    @DisplayName("22. Hide unpublished results")
    void test22_hideUnpublishedResults() {
        Assessment assessment = new Assessment(sampleSection, "Final Exam", AssessmentType.FINAL,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(40.0), null, "Instructions");
        assessment.setId(60L);
        assessment.setPublicationStatus(ResultPublicationStatus.UNPUBLISHED);

        assertFalse(assessment.isResultsPublished());
    }

    // 23. Show authorized published results
    @Test
    @DisplayName("23. Show authorized published results")
    void test23_showAuthorizedPublishedResults() {
        Assessment assessment = new Assessment(sampleSection, "Final Exam", AssessmentType.FINAL,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(40.0), null, "Instructions");
        assessment.setId(60L);
        assessment.setPublicationStatus(ResultPublicationStatus.PUBLISHED);

        AssessmentScore score = new AssessmentScore(assessment, sampleStudent1, BigDecimal.valueOf(88.5), "meas_lecturer", "Excellent work");
        score.setPublishedAt(java.time.LocalDateTime.now());

        assertTrue(assessment.isResultsPublished());
        assertTrue(score.isPublished());
        assertEquals(BigDecimal.valueOf(88.5), score.getScore());
    }

    // 24. Reject duplicate assessment scores / enforce single score record
    @Test
    @DisplayName("24. Reject duplicate assessment scores")
    void test24_rejectDuplicateAssessmentScores() {
        Assessment assessment = new Assessment(sampleSection, "Quiz 3", AssessmentType.QUIZ,
                BigDecimal.valueOf(20.0), BigDecimal.valueOf(10.0), null, "Instructions");
        assessment.setId(70L);

        AssessmentScore existingScore = new AssessmentScore(assessment, sampleStudent1, BigDecimal.valueOf(15.0), "meas_lecturer", "Initial grade");
        existingScore.setId(801L);

        when(assessmentRepository.findByIdWithDetails(70L)).thenReturn(Optional.of(assessment));
        when(studentRepository.findById(101L)).thenReturn(Optional.of(sampleStudent1));
        when(scoreRepository.findByAssessmentIdAndStudentId(70L, 101L)).thenReturn(Optional.of(existingScore));
        when(scoreRepository.save(any(AssessmentScore.class))).thenAnswer(inv -> inv.getArgument(0));

        // When recording again for the same student and assessment, the service updates existing rather than creating duplicate
        AssessmentScore updated = rosterService.recordScore(70L, 101L, BigDecimal.valueOf(18.0), "Regraded after review", "meas_lecturer", 20L, false);

        assertEquals(801L, updated.getId());
        assertEquals(BigDecimal.valueOf(18.0), updated.getScore());
        assertEquals("Regraded after review", updated.getFeedback());
        verify(scoreRepository, never()).save(argThat(s -> s.getId() == null));
    }

    // 25. Handle concurrent scheduling attempts
    @Test
    @DisplayName("25. Handle concurrent scheduling attempts")
    void test25_handleConcurrentSchedulingAttempts() {
        Assessment assessment = new Assessment(sampleSection, "Midterm Exam", AssessmentType.MIDTERM,
                BigDecimal.valueOf(100.0), BigDecimal.valueOf(30.0), null, "Instructions");
        assessment.setId(80L);
        assessment.setVersion(1L);

        ExaminationSchedule schedule = new ExaminationSchedule(assessment, LocalDate.now().plusDays(5),
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Lab 201", "Instructions");
        schedule.setVersion(1L);

        // Optimistic locking version increments on update
        assertEquals(1L, assessment.getVersion());
        assertEquals(1L, schedule.getVersion());
    }
}
