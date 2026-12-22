package com.sums.university.service;

import com.sums.university.dto.examination.AssessmentForm;
import com.sums.university.dto.examination.ExamTimetableItemDTO;
import com.sums.university.dto.examination.ExaminationScheduleForm;
import com.sums.university.entity.*;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.ExaminationScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExaminationServiceTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private ExaminationScheduleRepository scheduleRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @InjectMocks
    private ExaminationService examinationService;

    private Course sampleCourse;
    private User sampleLecturer;
    private ClassSection sampleSection;
    private Assessment sampleAssessment;
    private ExaminationSchedule sampleSchedule;

    @BeforeEach
    void setUp() {
        sampleCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Desc");
        sampleCourse.setId(10L);

        sampleLecturer = new User("lecturer", "lec@sums.edu.kh", "hash", new Role("ROLE_LECTURER", "Lecturer"), "Dr. Jenkins");
        sampleLecturer.setId(2L);

        sampleSection = new ClassSection(sampleCourse, "SEC-01", sampleLecturer, "2026/2027", "Semester II", 30, "Lab 205");
        sampleSection.setId(100L);

        sampleAssessment = new Assessment(sampleSection, "Midterm Exam", AssessmentType.MIDTERM,
                new BigDecimal("100.00"), new BigDecimal("30.00"),
                LocalDateTime.of(2026, 11, 12, 9, 0), "Instructions");
        sampleAssessment.setId(200L);
        sampleAssessment.setPublished(true);

        sampleSchedule = new ExaminationSchedule(sampleAssessment, LocalDate.of(2026, 11, 12),
                LocalTime.of(9, 0), LocalTime.of(11, 30), "Lecture Hall 4B", "ID card required");
        sampleSchedule.setId(300L);
    }

    @Test
    @DisplayName("1. Create assessment successfully with positive score and weight")
    void testCreateAssessmentSuccess() {
        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Final Comprehensive Exam");
        form.setType(AssessmentType.FINAL);
        form.setMaxScore(new BigDecimal("100.00"));
        form.setWeightPercentage(new BigDecimal("40.00"));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(assessmentRepository.save(any(Assessment.class))).thenReturn(sampleAssessment);

        Assessment created = examinationService.createAssessment(form, "lecturer");

        assertNotNull(created);
        assertEquals(200L, created.getId());
        verify(assessmentRepository).save(any(Assessment.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("2. Reject invalid non-positive maximum score")
    void testRejectInvalidMaxScore() {
        AssessmentForm form = new AssessmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Quiz 1");
        form.setType(AssessmentType.QUIZ);
        form.setMaxScore(BigDecimal.ZERO); // Invalid!
        form.setWeightPercentage(new BigDecimal("10.00"));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                examinationService.createAssessment(form, "lecturer"));

        assertTrue(ex.getMessage().contains("strictly positive"));
        verify(assessmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("3. Schedule examination successfully with valid times and room")
    void testScheduleExaminationSuccess() {
        ExaminationScheduleForm form = new ExaminationScheduleForm();
        form.setAssessmentId(200L);
        form.setExamDate(LocalDate.of(2026, 11, 12));
        form.setStartTime(LocalTime.of(9, 0));
        form.setEndTime(LocalTime.of(11, 30));
        form.setClassroom("Lecture Hall 4B");

        when(assessmentRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(sampleAssessment));
        when(scheduleRepository.findRoomConflicts(any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(scheduleRepository.save(any(ExaminationSchedule.class))).thenReturn(sampleSchedule);

        ExaminationSchedule scheduled = examinationService.scheduleExamination(form, "admin");

        assertNotNull(scheduled);
        assertEquals(300L, scheduled.getId());
        verify(scheduleRepository).save(any(ExaminationSchedule.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("4. Reject overlapping examination schedules where room is already occupied")
    void testRejectOverlappingExamRoom() {
        ExaminationScheduleForm form = new ExaminationScheduleForm();
        form.setAssessmentId(200L);
        form.setExamDate(LocalDate.of(2026, 11, 12));
        form.setStartTime(LocalTime.of(9, 0));
        form.setEndTime(LocalTime.of(11, 30));
        form.setClassroom("Lecture Hall 4B");

        when(assessmentRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(sampleAssessment));
        // Simulate existing conflict in Lecture Hall 4B
        when(scheduleRepository.findRoomConflicts(eq("Lecture Hall 4B"), any(), any(), any(), any()))
                .thenReturn(List.of(sampleSchedule));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                examinationService.scheduleExamination(form, "admin"));

        assertTrue(ex.getMessage().contains("Classroom conflict"));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    @DisplayName("5. Hide unpublished examination results from student exam timetable")
    void testHideUnpublishedExamsFromStudents() {
        // Create an unpublished assessment schedule
        Assessment unpublished = new Assessment(sampleSection, "Draft Quiz", AssessmentType.QUIZ,
                new BigDecimal("50.00"), new BigDecimal("10.00"), LocalDateTime.now(), "Notes");
        unpublished.setPublished(false);

        ExaminationSchedule unpubSchedule = new ExaminationSchedule(unpublished, LocalDate.of(2026, 12, 1),
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Lab 205", "Draft");

        when(scheduleRepository.findStudentExamTimetable(1L)).thenReturn(List.of(sampleSchedule, unpubSchedule));

        List<ExamTimetableItemDTO> studentExams = examinationService.getStudentExamTimetable(1L);

        // Only the published exam (sampleSchedule) should be included!
        assertEquals(1, studentExams.size());
        assertEquals("Midterm Exam", studentExams.get(0).getTitle());
    }
}
