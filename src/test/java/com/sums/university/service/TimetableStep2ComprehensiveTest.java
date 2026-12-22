package com.sums.university.service;

import com.sums.university.dto.classroom.ClassroomForm;
import com.sums.university.dto.timetable.ClassScheduleForm;
import com.sums.university.dto.timetable.TimetableSlotDTO;
import com.sums.university.entity.*;
import com.sums.university.exception.ScheduleConflictException;
import com.sums.university.repository.*;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimetableStep2ComprehensiveTest {

    @Mock
    private ClassScheduleRepository classScheduleRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    private ScheduleConflictService conflictService;
    private TimetableService timetableService;
    private ClassroomService classroomService;
    private EnrollmentService enrollmentService;

    private Course sampleCourse;
    private User sampleLecturer;
    private ClassSection sampleSection;
    private Classroom sampleClassroom;
    private ClassSchedule sampleSchedule;
    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        conflictService = new ScheduleConflictService(classScheduleRepository);
        timetableService = new TimetableService(classScheduleRepository, classSectionRepository,
                auditLogRepository, conflictService, classroomRepository);
        classroomService = new ClassroomService(classroomRepository, auditLogRepository);
        enrollmentService = new EnrollmentService(enrollmentRepository, studentRepository,
                classSectionRepository, conflictService, auditLogRepository);

        sampleCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Core course");
        sampleCourse.setId(10L);

        sampleLecturer = new User("lecturer", "lec@sums.edu.kh", "hash", new Role("ROLE_LECTURER", "Lecturer"), "Dr. Sarah Jenkins");
        sampleLecturer.setId(2L);

        sampleSection = new ClassSection(sampleCourse, "SEC-01", sampleLecturer, "2026/2027", "Semester II", 30, "Lab 205");
        sampleSection.setId(100L);

        sampleClassroom = new Classroom("ICT Center", "Lab 205", "Software Engineering Lab", 35, RoomType.COMPUTER_LAB);
        sampleClassroom.setId(20L);
        sampleClassroom.setActive(true);

        sampleSchedule = new ClassSchedule(sampleSection, sampleClassroom, DayOfWeek.TUESDAY,
                LocalTime.of(10, 30), LocalTime.of(12, 0),
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 31));
        sampleSchedule.setId(500L);
        sampleSchedule.setClassroom("Lab 205");

        sampleStudent = new Student("Meng", "Hong", "SUMS001", "m.hong@sums.edu.kh", "012345678");
        sampleStudent.setId(1L);
    }

    @Test
    @DisplayName("1. Create valid schedule succeeds and audits record")
    void testCreateValidSchedule() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroomId(20L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));
        form.setEffectiveStartDate(LocalDate.of(2026, 9, 1));
        form.setEffectiveEndDate(LocalDate.of(2027, 1, 31));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classroomRepository.findById(20L)).thenReturn(Optional.of(sampleClassroom));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findSectionConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.save(any(ClassSchedule.class))).thenReturn(sampleSchedule);

        ClassSchedule created = timetableService.createSchedule(form, "admin");

        assertNotNull(created);
        assertEquals(500L, created.getId());
        verify(classScheduleRepository).save(any(ClassSchedule.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("2. Reject invalid time range: start time after end time")
    void testRejectInvalidTimeRange_StartAfterEnd() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(14, 0));
        form.setEndTime(LocalTime.of(12, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertTrue(ex.getMessage().contains("must be before end time"));
    }

    @Test
    @DisplayName("3. Reject invalid time range: start time equals end time")
    void testRejectInvalidTimeRange_StartEqualsEnd() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 0));
        form.setEndTime(LocalTime.of(10, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertTrue(ex.getMessage().contains("must be before end time"));
    }

    @Test
    @DisplayName("4. Reject invalid effective date range: end date precedes start date")
    void testRejectInvalidEffectiveDates_EndBeforeStart() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 0));
        form.setEndTime(LocalTime.of(11, 30));
        form.setEffectiveStartDate(LocalDate.of(2027, 2, 1));
        form.setEffectiveEndDate(LocalDate.of(2026, 9, 1)); // end before start

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertTrue(ex.getMessage().contains("cannot be after end date"));
    }

    @Test
    @DisplayName("5. Reject nonexistent class section")
    void testRejectNonExistentClassSection() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(999L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 0));
        form.setEndTime(LocalTime.of(11, 30));

        when(classSectionRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertTrue(ex.getMessage().contains("Class section not found"));
    }

    @Test
    @DisplayName("6. Reject inactive classroom")
    void testRejectInactiveClassroom() {
        sampleClassroom.setActive(false); // Inactive

        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroomId(20L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 0));
        form.setEndTime(LocalTime.of(11, 30));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classroomRepository.findById(20L)).thenReturn(Optional.of(sampleClassroom));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertTrue(ex.getMessage().contains("is inactive"));
    }

    @Test
    @DisplayName("7. Reject insufficient classroom capacity")
    void testRejectInsufficientClassroomCapacity() {
        sampleClassroom.setCapacity(20); // Room holds 20
        sampleSection.setCapacity(30);   // Section needs 30

        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroomId(20L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 0));
        form.setEndTime(LocalTime.of(11, 30));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classroomRepository.findById(20L)).thenReturn(Optional.of(sampleClassroom));

        ScheduleConflictException ex = assertThrows(ScheduleConflictException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertEquals("CAPACITY_EXCEEDED", ex.getConflictType());
        assertTrue(ex.getMessage().contains("is insufficient for class section capacity"));
    }

    @Test
    @DisplayName("8. Detect classroom overlap conflict")
    void testDetectClassroomOverlap() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(11, 0)); // 11:00-12:30 overlaps with 10:30-12:00
        form.setEndTime(LocalTime.of(12, 30));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classScheduleRepository.findClassroomConflicts(eq("Lab 205"), eq(DayOfWeek.TUESDAY), any(), any(), any()))
                .thenReturn(List.of(sampleSchedule));

        ScheduleConflictException ex = assertThrows(ScheduleConflictException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertEquals("CLASSROOM_OVERLAP", ex.getConflictType());
        assertTrue(ex.getMessage().contains("Classroom conflict"));
    }

    @Test
    @DisplayName("9. Detect lecturer overlap conflict")
    void testDetectLecturerOverlap() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Room 301"); // different room
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30)); // same time
        form.setEndTime(LocalTime.of(12, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(eq(2L), eq(DayOfWeek.TUESDAY), any(), any(), any()))
                .thenReturn(List.of(sampleSchedule));

        ScheduleConflictException ex = assertThrows(ScheduleConflictException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertEquals("LECTURER_OVERLAP", ex.getConflictType());
        assertTrue(ex.getMessage().contains("Lecturer conflict"));
    }

    @Test
    @DisplayName("10. Detect same class section double booking")
    void testDetectSameSectionOverlap() {
        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Room 301");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findSectionConflicts(eq(100L), eq(DayOfWeek.TUESDAY), any(), any(), any()))
                .thenReturn(List.of(sampleSchedule));

        ScheduleConflictException ex = assertThrows(ScheduleConflictException.class, () ->
                timetableService.createSchedule(form, "admin"));
        assertEquals("SECTION_OVERLAP", ex.getConflictType());
        assertTrue(ex.getMessage().contains("Class Section conflict"));
    }

    @Test
    @DisplayName("11. Allow adjacent non-overlapping time slots (e.g. 08:30-10:00 and 10:00-11:30)")
    void testAllowAdjacentTimeSlots() {
        // Query returns empty list because startTime < existing.endTime AND existing.startTime < endTime evaluates to false for adjacent intervals
        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findSectionConflicts(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.save(any(ClassSchedule.class))).thenReturn(sampleSchedule);

        ClassScheduleForm form = new ClassScheduleForm();
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(12, 0)); // Begins exactly when sampleSchedule (10:30-12:00) ends!
        form.setEndTime(LocalTime.of(13, 30));

        assertDoesNotThrow(() -> timetableService.createSchedule(form, "admin"));
    }

    @Test
    @DisplayName("12. Exclude current schedule during editing so it does not conflict with itself")
    void testExcludeCurrentScheduleDuringEdit() {
        when(classScheduleRepository.findById(500L)).thenReturn(Optional.of(sampleSchedule));
        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        // Repository excludes scheduleId 500L, so no conflict is returned
        when(classScheduleRepository.findClassroomConflicts(eq("Lab 205"), eq(DayOfWeek.TUESDAY), any(), any(), eq(500L)))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(eq(2L), eq(DayOfWeek.TUESDAY), any(), any(), eq(500L)))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findSectionConflicts(eq(100L), eq(DayOfWeek.TUESDAY), any(), any(), eq(500L)))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.save(any(ClassSchedule.class))).thenReturn(sampleSchedule);

        ClassScheduleForm form = new ClassScheduleForm();
        form.setId(500L);
        form.setClassSectionId(100L);
        form.setClassroom("Lab 205");
        form.setDayOfWeek(DayOfWeek.TUESDAY);
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));

        ClassSchedule updated = timetableService.updateSchedule(500L, form, "admin");
        assertNotNull(updated);
        verify(classScheduleRepository).save(sampleSchedule);
    }

    @Test
    @DisplayName("13. Schedule cancellation sets status to CANCELLED and audits action")
    void testScheduleCancellation() {
        when(classScheduleRepository.findById(500L)).thenReturn(Optional.of(sampleSchedule));
        when(classScheduleRepository.save(any(ClassSchedule.class))).thenReturn(sampleSchedule);

        timetableService.cancelSchedule(500L, "admin");

        assertEquals(ScheduleStatus.CANCELLED, sampleSchedule.getStatus());
        verify(classScheduleRepository).save(sampleSchedule);
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("14. Schedule reactivation checks conflicts before setting back to ACTIVE")
    void testScheduleReactivation() {
        sampleSchedule.setStatus(ScheduleStatus.CANCELLED);

        when(classScheduleRepository.findById(500L)).thenReturn(Optional.of(sampleSchedule));
        when(classScheduleRepository.findClassroomConflicts(any(), any(), any(), any(), eq(500L)))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findLecturerConflicts(any(), any(), any(), any(), eq(500L)))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.findSectionConflicts(any(), any(), any(), any(), eq(500L)))
                .thenReturn(Collections.emptyList());
        when(classScheduleRepository.save(any(ClassSchedule.class))).thenReturn(sampleSchedule);

        timetableService.reactivateSchedule(500L, "admin");

        assertEquals(ScheduleStatus.ACTIVE, sampleSchedule.getStatus());
        verify(classScheduleRepository).save(sampleSchedule);
    }

    @Test
    @DisplayName("15. Student enrollment timetable conflict is detected and rejected by EnrollmentService")
    void testStudentEnrollmentConflictDetection() {
        Course course2 = new Course("CS301", "Database Systems II", 3, "Computer Science", "Desc");
        course2.setId(11L);
        ClassSection section2 = new ClassSection(course2, "SEC-02", sampleLecturer, "2026/2027", "Semester II", 35, "Room 402");
        section2.setId(200L);

        // Section2 meets on Tuesday 11:00-12:30 (overlaps with sampleSchedule Tuesday 10:30-12:00)
        ClassSchedule conflictSchedule = new ClassSchedule(section2, "Room 402", DayOfWeek.TUESDAY,
                LocalTime.of(11, 0), LocalTime.of(12, 30),
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 31));
        conflictSchedule.setId(600L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(classSectionRepository.findById(200L)).thenReturn(Optional.of(section2));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(1L, 200L)).thenReturn(false);
        when(enrollmentRepository.countByClassSectionIdAndStatus(200L, EnrollmentStatus.ENROLLED)).thenReturn(5L);

        // Target section schedules: conflictSchedule
        when(classScheduleRepository.findByClassSectionIdAndStatusOrderByDayOfWeekAscStartTimeAsc(200L, ScheduleStatus.ACTIVE))
                .thenReturn(List.of(conflictSchedule));
        // Student already enrolled in sampleSchedule
        when(classScheduleRepository.findByStudentEnrolledSchedules(1L, ScheduleStatus.ACTIVE))
                .thenReturn(List.of(sampleSchedule));

        ScheduleConflictException ex = assertThrows(ScheduleConflictException.class, () ->
                enrollmentService.enrollStudent(1L, 200L, "admin"));

        assertEquals("STUDENT_SCHEDULE_CONFLICT", ex.getConflictType());
        assertTrue(ex.getMessage().contains("Timetable conflict"));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("16. Student enrollment succeeds when timetable does not conflict")
    void testStudentEnrollmentNoConflictSucceeds() {
        Course course2 = new Course("CS301", "Database Systems II", 3, "Computer Science", "Desc");
        course2.setId(11L);
        ClassSection section2 = new ClassSection(course2, "SEC-02", sampleLecturer, "2026/2027", "Semester II", 35, "Room 402");
        section2.setId(200L);

        // Section2 meets on Wednesday (no Tuesday overlap)
        ClassSchedule wedSchedule = new ClassSchedule(section2, "Room 402", DayOfWeek.WEDNESDAY,
                LocalTime.of(8, 30), LocalTime.of(10, 0),
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 31));
        wedSchedule.setId(600L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(classSectionRepository.findById(200L)).thenReturn(Optional.of(section2));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(1L, 200L)).thenReturn(false);
        when(enrollmentRepository.countByClassSectionIdAndStatus(200L, EnrollmentStatus.ENROLLED)).thenReturn(5L);

        when(classScheduleRepository.findByClassSectionIdAndStatusOrderByDayOfWeekAscStartTimeAsc(200L, ScheduleStatus.ACTIVE))
                .thenReturn(List.of(wedSchedule));
        when(classScheduleRepository.findByStudentEnrolledSchedules(1L, ScheduleStatus.ACTIVE))
                .thenReturn(List.of(sampleSchedule));

        Enrollment mockSaved = new Enrollment(sampleStudent, section2, EnrollmentStatus.ENROLLED);
        mockSaved.setId(777L);
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(mockSaved);

        Enrollment result = enrollmentService.enrollStudent(1L, 200L, "admin");
        assertNotNull(result);
        assertEquals(777L, result.getId());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("17. Classroom CRUD: create, reject duplicate room code, toggle active")
    void testClassroomManagement() {
        ClassroomForm form = new ClassroomForm();
        form.setBuildingName("East Wing");
        form.setRoomCode("Room 402");
        form.setCapacity(40);
        form.setRoomType(RoomType.LECTURE_ROOM);
        form.setActive(true);

        when(classroomRepository.existsByBuildingNameAndRoomCode("East Wing", "Room 402")).thenReturn(false);
        Classroom savedRoom = new Classroom("East Wing", "Room 402", null, 40, RoomType.LECTURE_ROOM);
        savedRoom.setId(25L);
        when(classroomRepository.save(any(Classroom.class))).thenReturn(savedRoom);

        Classroom created = classroomService.createClassroom(form, "admin");
        assertNotNull(created);
        assertEquals("Room 402", created.getRoomCode());

        // Reject duplicate in same building
        when(classroomRepository.existsByBuildingNameAndRoomCode("East Wing", "Room 402")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> classroomService.createClassroom(form, "admin"));

        // Toggle active
        when(classroomRepository.findById(25L)).thenReturn(Optional.of(savedRoom));
        classroomService.toggleClassroomActive(25L, "admin");
        assertFalse(savedRoom.isActive());
    }
}
