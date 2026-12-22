package com.sums.university.service;

import com.sums.university.dto.attendance.AttendanceSessionForm;
import com.sums.university.dto.attendance.AttendanceSummaryDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceSessionRepository sessionRepository;

    @Mock
    private AttendanceRecordRepository recordRepository;

    @Mock
    private AttendanceChangeLogRepository changeLogRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private ClassScheduleRepository classScheduleRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @Spy
    private AttendanceCalculationService calculationService = new AttendanceCalculationService();

    @InjectMocks
    private AttendanceService attendanceService;

    private Course sampleCourse;
    private User sampleLecturer;
    private ClassSection sampleSection;
    private Student sampleStudent;
    private AttendanceSession sampleSession;

    @BeforeEach
    void setUp() {
        sampleCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Desc");
        sampleCourse.setId(10L);

        sampleLecturer = new User("lecturer", "lec@sums.edu.kh", "hash", new Role("ROLE_LECTURER", "Lecturer"), "Dr. Jenkins");
        sampleLecturer.setId(2L);

        sampleSection = new ClassSection(sampleCourse, "SEC-01", sampleLecturer, "2026/2027", "Semester II", 30, "Lab 205");
        sampleSection.setId(100L);

        sampleStudent = new Student("SUMS001", "Meng", "Hong", "menghong@example.com", "012345678");
        sampleStudent.setId(1L);

        sampleSession = new AttendanceSession(sampleSection, LocalDate.now(), LocalTime.of(10, 30), LocalTime.of(12, 0), "lecturer", "Session 1");
        sampleSession.setId(50L);
    }

    @Test
    @DisplayName("1. Create attendance session successfully")
    void testCreateAttendanceSession() {
        AttendanceSessionForm form = new AttendanceSessionForm();
        form.setClassSectionId(100L);
        form.setSessionDate(LocalDate.now());
        form.setStartTime(LocalTime.of(10, 30));
        form.setEndTime(LocalTime.of(12, 0));
        form.setTopic("Spring Data JPA Intro");

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(sessionRepository.existsByClassSectionIdAndSessionDateAndStartTime(eq(100L), any(LocalDate.class), eq(LocalTime.of(10, 30))))
                .thenReturn(false);
        when(sessionRepository.save(any(AttendanceSession.class))).thenReturn(sampleSession);

        AttendanceSession created = attendanceService.createSession(form, "lecturer");

        assertNotNull(created);
        assertEquals(50L, created.getId());
        verify(sessionRepository).save(any(AttendanceSession.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("2. Mark student attendance records with enrollment verification")
    void testMarkAttendanceRecords() {
        when(sessionRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(sampleSession));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(1L, 100L)).thenReturn(true);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(recordRepository.findByAttendanceSessionIdAndStudentId(50L, 1L)).thenReturn(Optional.empty());

        attendanceService.saveAttendanceRecords(
                50L,
                Map.of(1L, AttendanceStatus.PRESENT),
                Map.of(1L, "On time"),
                "lecturer"
        );

        verify(recordRepository).save(any(AttendanceRecord.class));
        verify(sessionRepository).save(sampleSession);
        assertEquals(SessionStatus.OPEN, sampleSession.getStatus());
    }

    @Test
    @DisplayName("3. Duplicate attendance updates existing record instead of inserting new")
    void testUpdateExistingAttendanceRecord() {
        AttendanceRecord existingRecord = new AttendanceRecord(sampleSession, sampleStudent, AttendanceStatus.ABSENT, "Absent", "lecturer");

        when(sessionRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(sampleSession));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(1L, 100L)).thenReturn(true);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(recordRepository.findByAttendanceSessionIdAndStudentId(50L, 1L)).thenReturn(Optional.of(existingRecord));

        attendanceService.saveAttendanceRecords(
                50L,
                Map.of(1L, AttendanceStatus.PRESENT),
                Map.of(1L, "Updated to present"),
                "lecturer"
        );

        assertEquals(AttendanceStatus.PRESENT, existingRecord.getStatus());
        assertEquals("Updated to present", existingRecord.getRemarks());
        verify(recordRepository).save(existingRecord);
    }

    @Test
    @DisplayName("4. Attendance percentage calculation formula: (Present + Late) / (Present + Late + Absent) * 100")
    void testAttendancePercentageCalculation() {
        // 8 Present, 1 Late, 1 Absent, 2 Excused
        // Eligible = 8 + 1 + 1 = 10
        // Attended = 8 + 1 = 9 -> 90.0%
        AttendanceSummaryDTO summary = new AttendanceSummaryDTO(12, 8, 1, 1, 2);

        assertEquals(new BigDecimal("90.0"), summary.getAttendancePercentage());
        assertEquals("90.0%", summary.getPercentageDisplay());
    }

    @Test
    @DisplayName("5. No attendance records produces 'Not available' display, not 0%")
    void testNoAttendanceRecordsPercentage() {
        AttendanceSummaryDTO summary = new AttendanceSummaryDTO(0, 0, 0, 0, 0);

        assertNull(summary.getAttendancePercentage());
        assertEquals("Not available", summary.getPercentageDisplay());
    }

    @Test
    @DisplayName("6. Reject unauthorized lecturer modifying another lecturer's class section")
    void testLecturerOwnershipRejection() {
        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));

        // Sample section is assigned to lecturer ID 2L. Calling with lecturer ID 99L should be rejected:
        assertThrows(AccessDeniedException.class, () ->
                attendanceService.verifyLecturerSectionOwnership(100L, 99L, false));
    }
}
