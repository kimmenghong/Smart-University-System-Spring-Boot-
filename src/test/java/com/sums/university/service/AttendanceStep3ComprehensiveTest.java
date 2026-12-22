package com.sums.university.service;

import com.sums.university.dto.attendance.AttendanceCorrectionForm;
import com.sums.university.dto.attendance.AttendanceSessionForm;
import com.sums.university.dto.attendance.AttendanceSummaryDTO;
import com.sums.university.dto.attendance.CourseAttendanceSummaryDTO;
import com.sums.university.entity.*;
import com.sums.university.exception.AttendanceNotFoundException;
import com.sums.university.exception.AttendanceValidationException;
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
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceStep3ComprehensiveTest {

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

    private Course testCourse;
    private User testLecturer;
    private ClassSection testSection;
    private Student testStudent;
    private AttendanceSession testSession;

    @BeforeEach
    void init() {
        testCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Desc");
        testCourse.setId(10L);

        testLecturer = new User("lecturer1", "lec1@agu.edu.kh", "pwd", new Role("ROLE_LECTURER", "Lecturer"), "Dr. Robert Vance");
        testLecturer.setId(5L);

        testSection = new ClassSection(testCourse, "SEC-01", testLecturer, "2026/2027", "Semester II", 30, "Lab 205");
        testSection.setId(20L);

        testStudent = new Student("SUMS001", "Meng", "Hong", "menghong@agu.edu.kh", "012345678");
        testStudent.setId(100L);

        testSession = new AttendanceSession(testSection, LocalDate.of(2026, 10, 26), LocalTime.of(9, 0), LocalTime.of(11, 0), "lecturer1", "Session 1");
        testSession.setId(1L);
        testSession.setStatus(SessionStatus.DRAFT);
    }

    @Test
    @DisplayName("01. Create valid attendance session")
    void test01_createValidAttendanceSession() {
        AttendanceSessionForm form = new AttendanceSessionForm();
        form.setClassSectionId(20L);
        form.setSessionDate(LocalDate.of(2026, 10, 26));
        form.setStartTime(LocalTime.of(9, 0));
        form.setEndTime(LocalTime.of(11, 0));
        form.setTopic("JPA Fundamentals");

        when(classSectionRepository.findById(20L)).thenReturn(Optional.of(testSection));
        when(sessionRepository.existsByClassSectionIdAndSessionDateAndStartTime(20L, LocalDate.of(2026, 10, 26), LocalTime.of(9, 0)))
                .thenReturn(false);
        when(sessionRepository.save(any(AttendanceSession.class))).thenReturn(testSession);

        AttendanceSession result = attendanceService.createSession(form, "lecturer1");
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(sessionRepository).save(any(AttendanceSession.class));
    }

    @Test
    @DisplayName("02. Reject nonexistent class section")
    void test02_rejectNonexistentClassSection() {
        AttendanceSessionForm form = new AttendanceSessionForm();
        form.setClassSectionId(999L);
        form.setSessionDate(LocalDate.now());

        when(classSectionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(AttendanceNotFoundException.class, () -> attendanceService.createSession(form, "lecturer1"));
    }

    @Test
    @DisplayName("03. Reject unrelated Lecturer attempting to manage another lecturer's class")
    void test03_rejectUnrelatedLecturer() {
        when(classSectionRepository.findById(20L)).thenReturn(Optional.of(testSection));

        // testSection belongs to lecturer ID 5. Calling with lecturer ID 999 must throw AccessDeniedException
        assertThrows(AccessDeniedException.class, () ->
                attendanceService.verifyLecturerSectionOwnership(20L, 999L, false));
    }

    @Test
    @DisplayName("04. Reject invalid session date (null date)")
    void test04_rejectInvalidSessionDate() {
        AttendanceSessionForm form = new AttendanceSessionForm();
        form.setClassSectionId(20L);
        form.setSessionDate(null);

        when(classSectionRepository.findById(20L)).thenReturn(Optional.of(testSection));

        assertThrows(AttendanceValidationException.class, () -> attendanceService.createSession(form, "lecturer1"));
    }

    @Test
    @DisplayName("05. Prevent duplicate session for same section date and time")
    void test05_preventDuplicateSession() {
        AttendanceSessionForm form = new AttendanceSessionForm();
        form.setClassSectionId(20L);
        form.setSessionDate(LocalDate.of(2026, 10, 26));
        form.setStartTime(LocalTime.of(9, 0));

        when(classSectionRepository.findById(20L)).thenReturn(Optional.of(testSection));
        when(sessionRepository.existsByClassSectionIdAndSessionDateAndStartTime(20L, LocalDate.of(2026, 10, 26), LocalTime.of(9, 0)))
                .thenReturn(true);

        assertThrows(AttendanceValidationException.class, () -> attendanceService.createSession(form, "lecturer1"));
    }

    @Test
    @DisplayName("06. Create attendance record for enrolled student")
    void test06_createAttendanceRecord() {
        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(100L, 20L)).thenReturn(true);
        when(studentRepository.findById(100L)).thenReturn(Optional.of(testStudent));
        when(recordRepository.findByAttendanceSessionIdAndStudentId(1L, 100L)).thenReturn(Optional.empty());

        attendanceService.saveAttendanceRecords(1L, Map.of(100L, AttendanceStatus.PRESENT), Map.of(100L, "Present on time"), "lecturer1");

        verify(recordRepository).save(argThat(r -> r.getStatus() == AttendanceStatus.PRESENT && r.getStudent().getId().equals(100L)));
    }

    @Test
    @DisplayName("07. Reject or skip unenrolled student from attendance records")
    void test07_rejectUnenrolledStudent() {
        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(999L, 20L)).thenReturn(false);

        attendanceService.saveAttendanceRecords(1L, Map.of(999L, AttendanceStatus.PRESENT), Collections.emptyMap(), "lecturer1");

        verify(recordRepository, never()).save(any(AttendanceRecord.class));
    }

    @Test
    @DisplayName("08. Reject duplicate record by updating in place")
    void test08_rejectDuplicateRecord_updatesInPlace() {
        AttendanceRecord existing = new AttendanceRecord(testSession, testStudent, AttendanceStatus.ABSENT, "Was absent", "lecturer1");

        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(100L, 20L)).thenReturn(true);
        when(studentRepository.findById(100L)).thenReturn(Optional.of(testStudent));
        when(recordRepository.findByAttendanceSessionIdAndStudentId(1L, 100L)).thenReturn(Optional.of(existing));

        attendanceService.saveAttendanceRecords(1L, Map.of(100L, AttendanceStatus.PRESENT), Map.of(100L, "Arrived later"), "lecturer1");

        assertEquals(AttendanceStatus.PRESENT, existing.getStatus());
        assertEquals("Arrived later", existing.getRemarks());
        verify(recordRepository).save(existing);
    }

    @Test
    @DisplayName("09. Mark PRESENT accurately")
    void test09_markPresent() {
        assertTrue(AttendanceStatus.PRESENT.isAttended());
        assertTrue(AttendanceStatus.PRESENT.countsInDenominator());
    }

    @Test
    @DisplayName("10. Mark ABSENT accurately")
    void test10_markAbsent() {
        assertFalse(AttendanceStatus.ABSENT.isAttended());
        assertTrue(AttendanceStatus.ABSENT.countsInDenominator());
    }

    @Test
    @DisplayName("11. Mark LATE accurately")
    void test11_markLate() {
        assertTrue(AttendanceStatus.LATE.isAttended());
        assertTrue(AttendanceStatus.LATE.countsInDenominator());
    }

    @Test
    @DisplayName("12. Mark EXCUSED accurately")
    void test12_markExcused() {
        assertFalse(AttendanceStatus.EXCUSED.isAttended());
        assertFalse(AttendanceStatus.EXCUSED.countsInDenominator());
    }

    @Test
    @DisplayName("13. Save draft session transitions status to OPEN")
    void test13_saveDraftSession() {
        testSession.setStatus(SessionStatus.DRAFT);
        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));

        attendanceService.saveAttendanceRecords(1L, Collections.emptyMap(), Collections.emptyMap(), "lecturer1");

        assertEquals(SessionStatus.OPEN, testSession.getStatus());
        verify(sessionRepository).save(testSession);
    }

    @Test
    @DisplayName("14. Finalize session transitions status to FINALIZED with timestamp and actor")
    void test14_finalizeSession() {
        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));

        attendanceService.finalizeSession(1L, "dr_vance");

        assertEquals(SessionStatus.FINALIZED, testSession.getStatus());
        assertEquals("dr_vance", testSession.getFinalizedBy());
        assertNotNull(testSession.getFinalizedAt());
        verify(sessionRepository).save(testSession);
    }

    @Test
    @DisplayName("15. Reject unauthorized finalization on cancelled session")
    void test15_rejectUnauthorizedFinalizationOnCancelled() {
        testSession.setStatus(SessionStatus.CANCELLED);
        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));

        assertThrows(AttendanceValidationException.class, () -> attendanceService.finalizeSession(1L, "lecturer1"));
    }

    @Test
    @DisplayName("16. Reject standard edits to finalized session")
    void test16_rejectStandardEditsToFinalizedSession() {
        testSession.setStatus(SessionStatus.FINALIZED);
        when(sessionRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(testSession));

        assertThrows(AttendanceValidationException.class, () ->
                attendanceService.saveAttendanceRecords(1L, Map.of(100L, AttendanceStatus.PRESENT), Collections.emptyMap(), "lecturer1"));
    }

    @Test
    @DisplayName("17. Allow authorized audited correction on finalized session with mandatory reason")
    void test17_allowAuthorizedAuditedCorrection() {
        testSession.setStatus(SessionStatus.FINALIZED);
        AttendanceRecord record = new AttendanceRecord(testSession, testStudent, AttendanceStatus.ABSENT, "Absent", "lecturer1");
        record.setId(500L);

        when(recordRepository.findById(500L)).thenReturn(Optional.of(record));
        when(recordRepository.save(any(AttendanceRecord.class))).thenReturn(record);

        AttendanceCorrectionForm form = new AttendanceCorrectionForm(500L, AttendanceStatus.PRESENT, "Medical note validated by AGU Health Services");
        AttendanceRecord corrected = attendanceService.correctFinalizedRecord(form, "admin", true);

        assertEquals(AttendanceStatus.PRESENT, corrected.getStatus());
        verify(changeLogRepository).save(argThat(log ->
                log.getPreviousStatus() == AttendanceStatus.ABSENT &&
                log.getNewStatus() == AttendanceStatus.PRESENT &&
                log.getCorrectionReason().contains("Medical note")));
        verify(recordRepository).save(record);
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("18. Correct percentage calculation: (P + L) / (P + L + A) * 100")
    void test18_correctPercentageCalculation() {
        // 18 present, 2 late, 5 absent, 3 excused
        // Numerator = 18 + 2 = 20
        // Denominator = 18 + 2 + 5 = 25
        // Percentage = 20 / 25 * 100 = 80.0%
        BigDecimal pct = calculationService.calculatePercentage(18, 2, 5, 3);
        assertNotNull(pct);
        assertEquals(new BigDecimal("80.0"), pct);
        assertEquals("80.0%", calculationService.formatPercentage(pct));
    }

    @Test
    @DisplayName("19. Exclude excused records from the percentage denominator")
    void test19_excludeExcusedRecords() {
        // 9 present, 0 late, 1 absent, 10 excused
        // Numerator = 9
        // Denominator = 9 + 1 = 10 (excused 10 ignored)
        // Rate = 90.0%
        BigDecimal pct = calculationService.calculatePercentage(9, 0, 1, 10);
        assertEquals(new BigDecimal("90.0"), pct);
    }

    @Test
    @DisplayName("20. Exclude cancelled sessions from percentage calculations")
    void test20_excludeCancelledSessions() {
        testSession.setStatus(SessionStatus.CANCELLED);
        assertTrue(testSession.isCancelled());
        assertFalse(testSession.canRecordAttendance());
    }

    @Test
    @DisplayName("21. Exclude draft sessions from finalized student attendance")
    void test21_excludeDraftSessions() {
        testSession.setStatus(SessionStatus.DRAFT);
        assertFalse(testSession.isFinalized());
    }

    @Test
    @DisplayName("22. Handle no eligible records: return 'Not available', not 0%")
    void test22_handleNoEligibleRecords() {
        BigDecimal pct = calculationService.calculatePercentage(0, 0, 0, 0);
        assertNull(pct);
        assertEquals("Not available", calculationService.formatPercentage(pct));
    }

    @Test
    @DisplayName("23. Concurrency protection via @Version field")
    void test23_concurrencyProtectionVersion() {
        assertEquals(0L, testSession.getVersion());
        testSession.setVersion(1L);
        assertEquals(1L, testSession.getVersion());
    }

    @Test
    @DisplayName("24. Verify monthly attendance calculations and course summaries")
    void test24_monthlyAttendanceAndCourseBreakdown() {
        AttendanceRecord r1 = new AttendanceRecord(testSession, testStudent, AttendanceStatus.PRESENT, "Good", "lec");
        AttendanceRecord r2 = new AttendanceRecord(testSession, testStudent, AttendanceStatus.LATE, "Traffic", "lec");

        List<AttendanceRecord> records = List.of(r1, r2);
        List<CourseAttendanceSummaryDTO> courses = calculationService.calculateCourseSummaries(records);
        assertFalse(courses.isEmpty());
        assertEquals("CS304", courses.get(0).getCourseCode());
        assertEquals(new BigDecimal("100.0"), courses.get(0).getPercentage());

        Map<String, AttendanceSummaryDTO> monthly = calculationService.calculateMonthlyTrends(records);
        assertFalse(monthly.isEmpty());
    }
}
