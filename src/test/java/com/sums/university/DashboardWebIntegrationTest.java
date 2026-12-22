package com.sums.university;

import com.sums.university.controller.DashboardController;
import com.sums.university.controller.StudentController;
import com.sums.university.dto.dashboard.DashboardAnalyticsDTO;
import com.sums.university.dto.dashboard.DashboardSummaryDTO;
import com.sums.university.dto.dashboard.StudentDashboardDTO;
import com.sums.university.entity.Student;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.service.DashboardService;
import com.sums.university.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class DashboardWebIntegrationTest {

    private MockMvc mockMvc;

    @Mock
    private DashboardService dashboardService;

    @Mock
    private StudentService studentService;

    private DashboardSummaryDTO mockSummary;
    private StudentDashboardDTO mockStudentDto;

    @BeforeEach
    void setUp() {
        DashboardController dashboardController = new DashboardController(dashboardService);
        StudentController studentController = new StudentController(studentService, org.mockito.Mockito.mock(com.sums.university.service.StudentPhotoService.class));
        com.sums.university.controller.HomeController homeController = new com.sums.university.controller.HomeController();

        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController, studentController, homeController).build();

        mockStudentDto = new StudentDashboardDTO(
                1L, "SUMS001", "Meng", "Hong", "menghong@example.com", "012345678",
                "Year 3, Semester II", "Faculty of Computer Science", true
        );

        mockSummary = new DashboardSummaryDTO();
        mockSummary.setCurrentStudent(mockStudentDto);
        mockSummary.setGreeting("Good afternoon");
        mockSummary.setCurrentTimeString("Tuesday, Oct 20, 2026 • 01:30 PM ICT");
        mockSummary.setTotalRegisteredStudents(1L);
        mockSummary.setAvailableStudents(List.of(mockStudentDto));
        mockSummary.setTodaysClassesDisplay("Not available");
        mockSummary.setAttendancePercentageDisplay("Not available");
        mockSummary.setOverallGradeDisplay("Not available");
        mockSummary.setClassRankDisplay("Not available");
        mockSummary.setGpaDisplay("Not available");
    }

    @Test
    @DisplayName("10. Correct rendering and view routing for Thymeleaf dashboard GET /dashboard")
    void testDashboardViewRouting() throws Exception {
        when(dashboardService.getDashboardSummary(null)).thenReturn(mockSummary);

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attributeExists("dashboard"))
                .andExpect(model().attribute("activeNav", "dashboard"));

        verify(dashboardService, times(1)).getDashboardSummary(null);
    }

    @Test
    @DisplayName("Root route GET / routes to public welcome view successfully without collision")
    void testRootRouteRouting() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(model().attribute("activePage", "home"));
    }

    @Test
    @DisplayName("Dashboard with ?studentId=1 loads student profile")
    void testDashboardWithStudentIdParam() throws Exception {
        when(dashboardService.getDashboardSummary(1L)).thenReturn(mockSummary);

        mockMvc.perform(get("/dashboard").param("studentId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attributeExists("dashboard"));

        verify(dashboardService, times(1)).getDashboardSummary(1L);
    }

    @Test
    @DisplayName("Dashboard with invalid student ID returns error view students/error")
    void testDashboardWithInvalidStudentId() throws Exception {
        when(dashboardService.getDashboardSummary(9999L)).thenThrow(new StudentNotFoundException(9999L));

        mockMvc.perform(get("/dashboard").param("studentId", "9999"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/error"))
                .andExpect(model().attributeExists("errorMessage"));

        verify(dashboardService, times(1)).getDashboardSummary(9999L);
    }

    @Test
    @DisplayName("Dashboard REST API summary endpoint returns JSON with live student data")
    void testDashboardSummaryRestApi() throws Exception {
        when(dashboardService.getDashboardSummary(1L)).thenReturn(mockSummary);

        mockMvc.perform(get("/dashboard/api/summary").param("studentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.currentStudent.studentCode").value("SUMS001"))
                .andExpect(jsonPath("$.currentStudent.firstName").value("Meng"))
                .andExpect(jsonPath("$.attendancePercentageDisplay").value("Not available"));

        verify(dashboardService, times(1)).getDashboardSummary(1L);
    }

    @Test
    @DisplayName("Dashboard REST API analytics endpoint returns JSON with chart data")
    void testDashboardAnalyticsRestApi() throws Exception {
        DashboardAnalyticsDTO mockAnalytics = new DashboardAnalyticsDTO();
        mockAnalytics.setHasData(true);
        mockAnalytics.setPerformanceLabels(List.of("Grade A", "Grade B"));
        mockAnalytics.setSubjectScores(List.of(88, 94));

        when(dashboardService.getDashboardAnalytics(1L)).thenReturn(mockAnalytics);

        mockMvc.perform(get("/dashboard/api/analytics").param("studentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.hasData").value(true))
                .andExpect(jsonPath("$.performanceLabels[0]").value("Grade A"))
                .andExpect(jsonPath("$.subjectScores[0]").value(88));

        verify(dashboardService, times(1)).getDashboardAnalytics(1L);
    }

    @Test
    @DisplayName("9. Preservation of existing Student CRUD routes: GET /students and GET /students/new")
    void testExistingStudentCrudPreserved() throws Exception {
        when(studentService.getAllStudents("")).thenReturn(Collections.emptyList());
        when(studentService.countStudents()).thenReturn(1L);

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"))
                .andExpect(model().attributeExists("students"))
                .andExpect(model().attribute("totalStudents", 1L));

        mockMvc.perform(get("/students/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().attributeExists("studentForm"))
                .andExpect(model().attribute("pageTitle", "Add New Student"));
    }
}
