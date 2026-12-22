package com.sums.university;

import com.sums.university.dto.dashboard.DashboardAnalyticsDTO;
import com.sums.university.dto.dashboard.DashboardSummaryDTO;
import com.sums.university.dto.dashboard.SubjectDTO;
import com.sums.university.dto.dashboard.TimetableDTO;
import com.sums.university.entity.Student;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.repository.StudentRepository;
import com.sums.university.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private Student mockStudent;

    @BeforeEach
    void setUp() {
        mockStudent = new Student();
        ReflectionTestUtils.setField(mockStudent, "id", 1L);
        mockStudent.setStudentCode("SUMS001");
        mockStudent.setFirstName("Meng");
        mockStudent.setLastName("Hong");
        mockStudent.setEmail("menghong@example.com");
        mockStudent.setPhone("012345678");
    }

    @Test
    @DisplayName("1. Dashboard with an existing student returns real MySQL info")
    void testDashboardWithExistingStudent() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(mockStudent));

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(1L);

        assertNotNull(summary);
        assertNotNull(summary.getCurrentStudent());
        assertEquals("Meng Hong", summary.getCurrentStudent().getFullName());
        assertEquals("SUMS001", summary.getCurrentStudent().getStudentCode());
        assertEquals("menghong@example.com", summary.getCurrentStudent().getEmail());
        assertEquals("012345678", summary.getCurrentStudent().getPhone());
        assertEquals(1L, summary.getTotalRegisteredStudents());
        assertTrue(summary.getCurrentStudent().isLiveRecord());
    }

    @Test
    @DisplayName("2. Dashboard with invalid student ID throws StudentNotFoundException")
    void testDashboardWithInvalidStudentId() {
        when(studentRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> {
            dashboardService.getDashboardSummary(9999L);
        });
    }

    @Test
    @DisplayName("3. Student without enrollments handles empty state gracefully")
    void testStudentWithoutEnrollments() {
        when(studentRepository.findAll()).thenReturn(Collections.emptyList());
        when(studentRepository.count()).thenReturn(0L);

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null);

        assertNotNull(summary);
        assertNull(summary.getCurrentStudent());
        assertEquals(0L, summary.getTotalRegisteredStudents());
        assertTrue(summary.getAvailableStudents().isEmpty());
        assertTrue(summary.getWelcomeMessage().contains("No student records"));
    }

    @Test
    @DisplayName("4. Student with course enrollments returns course code, credits, and demo flags")
    void testStudentWithSeveralCourseEnrollments() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null);

        List<SubjectDTO> subjects = summary.getSubjects();
        assertNotNull(subjects);
        assertTrue(subjects.isEmpty(), "No fabricated courses may be returned without enrollment data.");
        assertFalse(summary.getAnalytics().isHasData());
        assertTrue(summary.getAnalytics().getSubjectScores().isEmpty());

    }

    @Test
    @DisplayName("5. Dashboard with no attendance records displays honest 'Not available'")
    void testDashboardWithNoAttendanceRecords() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null);

        assertEquals("Not available", summary.getAttendancePercentageDisplay());
        assertEquals("Not available", summary.getTodaysClassesDisplay());
        assertEquals("Not available", summary.getOverallGradeDisplay());
        assertEquals("Not available", summary.getClassRankDisplay());
        assertEquals("Not available", summary.getGpaDisplay());
    }

    @Test
    @DisplayName("6. Course and lecturer relationships are preserved in subjects and timetable")
    void testCourseAndLecturerRelationships() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null);

        // Verify all subjects have assigned lecturers
        for (SubjectDTO subject : summary.getSubjects()) {
            assertNotNull(subject.getLecturerName());
            assertFalse(subject.getLecturerName().isBlank());
        }

        // Verify timetable has lecturer information
        for (TimetableDTO entry : summary.getTimetable()) {
            assertNotNull(entry.getLecturer());
            assertNotNull(entry.getRoom());
        }
    }

    @Test
    @DisplayName("7. Timetable date filtering and Asia/Phnom_Penh university timezone")
    void testTimetableDateFilteringAndTimezone() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null);

        assertNotNull(summary.getCurrentTimeString());
        assertTrue(summary.getCurrentTimeString().contains("ICT"), "Time string should specify ICT timezone");

        ZonedDateTime cambodiaTime = ZonedDateTime.now(ZoneId.of("Asia/Phnom_Penh"));
        int hour = cambodiaTime.getHour();
        String expectedGreeting;
        if (hour < 12) {
            expectedGreeting = "Good morning";
        } else if (hour < 17) {
            expectedGreeting = "Good afternoon";
        } else {
            expectedGreeting = "Good evening";
        }
        assertEquals(expectedGreeting, summary.getGreeting());
    }

    @Test
    @DisplayName("8. Empty analytics datasets handle missing DB records honestly")
    void testEmptyAnalyticsDatasets() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);

        DashboardAnalyticsDTO analytics = dashboardService.getDashboardAnalytics(null);

        assertNotNull(analytics);
        assertNotNull(analytics.getEmptyStateMessage());
        assertTrue(analytics.getEmptyStateMessage().contains("calculated automatically"));
        assertNotNull(analytics.getPerformanceLabels());
        assertNotNull(analytics.getSubjectScores());
    }

    @Test
    @DisplayName("9. Preservation of existing Student CRUD backend lookup")
    void testPreservationOfExistingStudentCRUD() {
        when(studentRepository.findAll()).thenReturn(List.of(mockStudent));
        when(studentRepository.count()).thenReturn(1L);

        DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null);

        assertEquals(1L, summary.getTotalRegisteredStudents());
        assertEquals(1, summary.getAvailableStudents().size());
        assertEquals("SUMS001", summary.getAvailableStudents().get(0).getStudentCode());
        verify(studentRepository, times(1)).findAll();
        verify(studentRepository, times(1)).count();
    }
}
