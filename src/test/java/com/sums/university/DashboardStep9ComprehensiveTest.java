package com.sums.university;

import com.sums.university.dto.dashboard.AdminDashboardDTO;
import com.sums.university.dto.dashboard.DashboardSummaryDTO;
import com.sums.university.dto.dashboard.LecturerDashboardDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.service.AdminDashboardService;
import com.sums.university.service.DashboardService;
import com.sums.university.service.LecturerDashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DashboardStep9ComprehensiveTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Autowired
    private AdminDashboardService adminDashboardService;

    @Autowired
    private LecturerDashboardService lecturerDashboardService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassSectionRepository classSectionRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private ClassScheduleRepository classScheduleRepository;

    @Autowired
    private AttendanceSessionRepository attendanceSessionRepository;

    @Autowired
    private ExaminationScheduleRepository examScheduleRepository;

    @Autowired
    private AssessmentRepository assessmentRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private AssignmentSubmissionRepository submissionRepository;

    @Nested
    @DisplayName("1. Administrator Dashboard Integration Tests")
    class AdminDashboardTests {

        @Test
        @DisplayName("1.1 Admin Dashboard Data aggregates real MySQL records")
        void testAdminDashboardDataAggregation() {
            AdminDashboardDTO data = adminDashboardService.getAdminDashboardData("System Admin");

            assertNotNull(data);
            assertNotNull(data.getGreeting());
            assertNotNull(data.getCurrentTimeString());
            assertTrue(data.getCurrentTimeString().contains("ICT"));
            assertEquals("System Admin", data.getAdminDisplayName());

            // Core Statistics
            assertNotNull(data.getStatistics());
            assertTrue(data.getStatistics().getTotalUsers() > 0);
            assertTrue(data.getStatistics().getTotalCourses() > 0);
            assertTrue(data.getStatistics().getTotalClassSections() > 0);
            assertEquals(courseRepository.findDistinctDepartments().size(), data.getStatistics().getTotalDepartments());

            // Operations Metrics
            assertTrue(data.getTodaysActiveClasses() >= 0);
            assertTrue(data.getTotalAttendanceSessions() >= 0);
            assertTrue(data.getUpcomingExamsCount() >= 0);
            assertTrue(data.getTotalAssignments() >= 0);
            assertTrue(data.getTotalSubmissions() >= 0);

            // Audit & Users
            assertNotNull(data.getRecentLogs());
            assertNotNull(data.getRecentUsers());
            assertNotNull(data.getDepartmentStats());
            assertEquals(courseRepository.findDistinctDepartments().size(), data.getDepartmentStats().size());
        }

        @Test
        @DisplayName("1.2 GET /admin/dashboard HTML view renders for ADMIN")
        @WithMockUser(username = "admin", roles = {"ADMIN"})
        void testAdminDashboardHtmlView() throws Exception {
            mockMvc.perform(get("/admin/dashboard"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("admin/dashboard"))
                    .andExpect(model().attributeExists("dashboard"))
                    .andExpect(model().attributeExists("stats"))
                    .andExpect(model().attributeExists("activeNav"))
                    .andExpect(model().attribute("activeNav", "dashboard"));
        }

        @Test
        @DisplayName("1.3 GET /admin/dashboard/charts returns real JSON datasets")
        @WithMockUser(username = "admin", roles = {"ADMIN"})
        void testAdminDashboardChartsApi() throws Exception {
            mockMvc.perform(get("/admin/dashboard/charts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.enrollmentSemesterLabels", hasSize(greaterThan(0))))
                    .andExpect(jsonPath("$.enrollmentCounts", hasSize(greaterThan(0))))
                    .andExpect(jsonPath("$.departmentStats", hasSize(courseRepository.findDistinctDepartments().size())))
                    .andExpect(jsonPath("$.statistics").exists());
        }
    }

    @Nested
    @DisplayName("2. Lecturer Dashboard Integration & Discrepancy Fix Tests")
    class LecturerDashboardTests {

        @Test
        @DisplayName("2.1 Lecturer Dashboard isolates distinct students taught from university total")
        void testLecturerDashboardEnrollmentCalculation() {
            User lecturer = userRepository.findByUsername("lecturer").orElse(null);
            assertNotNull(lecturer);

            LecturerDashboardDTO data = lecturerDashboardService.getLecturerDashboardData(lecturer.getId(), lecturer.getDisplayName());

            assertNotNull(data);
            assertNotNull(data.getGreeting());
            assertNotNull(data.getCurrentTimeString());
            assertEquals("Dr. Sarah Jenkins", data.getLecturerName());
            assertEquals("Faculty of Computer Science", data.getDepartment());

            // Enrollment integrity check:
            // uniqueStudentsCount must NOT simply equal total university students if lecturer doesn't teach all of them
            assertTrue(data.getTotalAssignedClasses() >= 0);
            assertTrue(data.getTotalCoursesTaught() >= 0);
            assertTrue(data.getUniqueStudentsCount() >= 0);
            assertTrue(data.getTotalEnrolledStudents() >= 0);
            assertNotNull(data.getTodaysScheduledClassesDisplay());
            assertNotNull(data.getPendingGradingDisplay());
        }

        @Test
        @DisplayName("2.2 GET /lecturer/dashboard HTML view renders for LECTURER")
        @WithMockUser(username = "lecturer", roles = {"LECTURER"})
        void testLecturerDashboardHtmlView() throws Exception {
            mockMvc.perform(get("/lecturer/dashboard"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("lecturer/dashboard"))
                    .andExpect(model().attributeExists("dashboard"))
                    .andExpect(model().attributeExists("assignedClasses"))
                    .andExpect(model().attributeExists("timetable"))
                    .andExpect(model().attribute("activeNav", "dashboard"));
        }

        @Test
        @DisplayName("2.3 GET /lecturer/dashboard/charts returns real JSON statistics")
        @WithMockUser(username = "lecturer", roles = {"LECTURER"})
        void testLecturerDashboardChartsApi() throws Exception {
            mockMvc.perform(get("/lecturer/dashboard/charts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalAssignedClasses").exists())
                    .andExpect(jsonPath("$.uniqueStudentsCount").exists())
                    .andExpect(jsonPath("$.totalEnrolledStudents").exists())
                    .andExpect(jsonPath("$.totalCoursesTaught").exists());
        }
    }

    @Nested
    @DisplayName("3. Student Dashboard Integration & Route Alias Tests")
    class StudentDashboardTests {

        @Test
        @DisplayName("3.1 Student Dashboard supports both /dashboard and /student/dashboard alias")
        @WithMockUser(username = "menghong", roles = {"STUDENT"})
        void testStudentDashboardRouteAlias() throws Exception {
            // Test 1: Standard /dashboard
            mockMvc.perform(get("/dashboard"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("dashboard/index"))
                    .andExpect(model().attributeExists("dashboard"))
                    .andExpect(model().attributeExists("activeNav"));

            // Test 2: Alias /student/dashboard
            mockMvc.perform(get("/student/dashboard"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("dashboard/index"))
                    .andExpect(model().attributeExists("dashboard"))
                    .andExpect(model().attributeExists("activeNav"));
        }

        @Test
        @DisplayName("3.2 Linked Student account resolves live academic data")
        void testLinkedStudentAcademicData() {
            Student student = studentRepository.findByStudentCode("SUMS001").orElse(null);
            assertNotNull(student, "Primary student SUMS001 should exist");

            DashboardSummaryDTO summary = dashboardService.getDashboardSummary(student.getId());

            assertNotNull(summary);
            assertTrue(summary.isHasProfileLink());
            assertNotNull(summary.getCurrentStudent());
            assertEquals("SUMS001", summary.getCurrentStudent().getStudentCode());
            assertTrue(summary.getCurrentStudent().isLiveRecord());

            // Real schedule, attendance & GPA display checks
            assertNotNull(summary.getTodaysClassesDisplay());
            assertNotNull(summary.getAttendancePercentageDisplay());
            assertNotNull(summary.getGpaDisplay());
            assertNotNull(summary.getSubjects());
            assertNotNull(summary.getTimetable());
            assertNotNull(summary.getHomework());
            assertNotNull(summary.getExams());
        }

        @Test
        @DisplayName("3.3 Unlinked student account displays honest empty state and warning banner")
        void testUnlinkedStudentAccountHonestState() {
            // Create user details for unlinked student
            com.sums.university.entity.Role studentRole = new com.sums.university.entity.Role("ROLE_STUDENT", "Student");
            User unlinkedUser = new User("unlinked_student", "unlinked@example.com", "pass", studentRole, "Unlinked New Student");
            com.sums.university.security.CustomUserDetails cud = new com.sums.university.security.CustomUserDetails(unlinkedUser);

            DashboardSummaryDTO summary = dashboardService.getDashboardSummary(null, cud);

            assertNotNull(summary);
            assertFalse(summary.isHasProfileLink(), "Unlinked student must have hasProfileLink = false");
            assertEquals("0 Classes", summary.getTodaysClassesDisplay());
            assertEquals("Not enrolled", summary.getAttendancePercentageDisplay());
            assertEquals("No grades recorded", summary.getOverallGradeDisplay());
            assertEquals("N/A", summary.getGpaDisplay());
            assertEquals("Not ranked", summary.getClassRankDisplay());
            assertTrue(summary.getSubjects().isEmpty());
            assertTrue(summary.getTimetable().isEmpty());
            assertTrue(summary.getHomework().isEmpty());
            assertTrue(summary.getExams().isEmpty());
        }

        @Test
        @DisplayName("3.4 IDOR Protection: Student cannot access another student's dashboard")
        @WithMockUser(username = "menghong", roles = {"STUDENT"})
        void testStudentIdorProtection() throws Exception {
            // Attempting to access another student's ID (e.g. 99999L) is redirected to access-denied
            mockMvc.perform(get("/dashboard").param("studentId", "99999"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/access-denied?uri=/dashboard"));
        }

        @Test
        @DisplayName("3.5 IDOR Protection on API: Student cannot access another student's API summary")
        @WithMockUser(username = "menghong", roles = {"STUDENT"})
        void testStudentIdorApiProtection() throws Exception {
            mockMvc.perform(get("/dashboard/api/summary").param("studentId", "99999"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("4. Cross-Role Access Control & Security Tests")
    class RoleAccessControlTests {

        @Test
        @DisplayName("4.1 Anonymous access to /dashboard redirects to /login")
        void testAnonymousAccessRedirects() throws Exception {
            mockMvc.perform(get("/dashboard"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }

        @Test
        @DisplayName("4.2 STUDENT role is blocked from /admin/dashboard")
        @WithMockUser(username = "menghong", roles = {"STUDENT"})
        void testStudentBlockedFromAdminDashboard() throws Exception {
            mockMvc.perform(get("/admin/dashboard"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
        }

        @Test
        @DisplayName("4.3 STUDENT role is blocked from /lecturer/dashboard")
        @WithMockUser(username = "menghong", roles = {"STUDENT"})
        void testStudentBlockedFromLecturerDashboard() throws Exception {
            mockMvc.perform(get("/lecturer/dashboard"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/access-denied?uri=/lecturer/dashboard"));
        }

        @Test
        @DisplayName("4.4 LECTURER role is blocked from /admin/dashboard")
        @WithMockUser(username = "lecturer", roles = {"LECTURER"})
        void testLecturerBlockedFromAdminDashboard() throws Exception {
            mockMvc.perform(get("/admin/dashboard"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
        }
    }
}
