package com.sums.university.service;

import com.sums.university.dto.timetable.ClassScheduleForm;
import com.sums.university.dto.timetable.TimetableSlotDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.ClassScheduleRepository;
import com.sums.university.repository.ClassSectionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimetableServiceTest {

    @Mock
    private ClassScheduleRepository classScheduleRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @InjectMocks
    private TimetableService timetableService;

    private Course sampleCourse;
    private User sampleLecturer;
    private ClassSection sampleSection;
    private ClassSchedule sampleSchedule;

    @BeforeEach
    void setUp() {
        sampleCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Desc");
        sampleCourse.setId(10L);

        sampleLecturer = new User("lecturer", "lec@sums.edu.kh", "hash", new Role("ROLE_LECTURER", "Lecturer"), "Dr. Jenkins");
        sampleLecturer.setId(2L);

        sampleSection = new ClassSection(sampleCourse, "SEC-01", sampleLecturer, "2026/2027", "Semester II", 30, "Lab 205");
        sampleSection.setId(100L);

        sampleSchedule = new ClassSchedule(sampleSection, "Lab 205", DayOfWeek.TUESDAY,
                LocalTime.of(10, 30), LocalTime.of(12, 0),
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 31));
        sampleSchedule.setId(500L);
    }

    @Test
    @DisplayName("1. Create valid class schedule succeeds and audits action")
    void testCreateValidSchedule() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.save(any(ClassSchedule.class))).thenReturn(sampleSchedule);

        ClassSchedule created = timetableService.createSchedule(form, "admin");

        assertNotNull(created);
        assertEquals(500L, created.getId());
        verify(classScheduleRepository).save(any(ClassSchedule.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("2. Reject invalid time range where startTime is after or equal to endTime")
    void testRejectInvalidTimeRange() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(14, 0));
        form.setEndTime(LocalTime.of(12, 0)); // end before start!

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                timetableService.createSchedule(form, "admin"));

        assertTrue(ex.getMessage().contains("must be before end time"));
        verify(classScheduleRepository, never()).save(any());
    }

    @Test
    @DisplayName("3. Classroom conflict is detected and rejected")
    void testDetectClassroomConflict() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        // Simulate existing schedule occupying Lab 205
        when(classScheduleRepository.findClassroomConflicts(eq("Lab 205"), eq(DayOfWeek.TUESDAY), any(), any(), any()))
                .thenReturn(List.of(sampleSchedule));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                timetableService.createSchedule(form, "admin"));

        assertTrue(ex.getMessage().contains("Classroom conflict"));
        verify(classScheduleRepository, never()).save(any());
    }

    @Test
    @DisplayName("4. Lecturer schedule conflict is detected and rejected")
    void testDetectLecturerConflict() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Room 101");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        // Simulate lecturer already teaching another class
        when(classScheduleRepository.findLecturerConflicts(eq(2L), eq(DayOfWeek.TUESDAY), any(), any(), any()))
                .thenReturn(List.of(sampleSchedule));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                timetableService.createSchedule(form, "admin"));

        assertTrue(ex.getMessage().contains("Lecturer conflict"));
        verify(classScheduleRepository, never()).save(any());
    }

    @Test
    @DisplayName("5. Student enrolled-class timetable returns enrolled schedules only")
    void testStudentEnrolledTimetable() {
        when(classScheduleRepository.findByStudentEnrolledSchedules(eq(1L), eq(ScheduleStatus.ACTIVE)))
                .thenReturn(List.of(sampleSchedule));

        List<TimetableSlotDTO> slots = timetableService.getStudentTimetableSlots(1L);

        assertEquals(1, slots.size());
        assertEquals("CS304", slots.get(0).getCourseCode());
        assertEquals("Java Web Development", slots.get(0).getCourseTitle());
    }
}
