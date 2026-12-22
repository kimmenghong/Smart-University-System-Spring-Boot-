package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AttendanceControllerSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private User adminUser;
    private User lecturerUser;
    private User studentUser;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        Role adminRole = roleRepository.findByName(SecurityTestFixtures.ROLE_ADMIN).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_ADMIN);
            r.setDescription("Administrator");
            return roleRepository.save(r);
        });

        Role lecturerRole = roleRepository.findByName(SecurityTestFixtures.ROLE_LECTURER).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_LECTURER);
            r.setDescription("Lecturer");
            return roleRepository.save(r);
        });

        Role studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            r.setDescription("Student");
            return roleRepository.save(r);
        });

        adminUser = userRepository.findByUsername("att_test_admin").orElseGet(() -> {
            User u = TestDataFactory.createActiveUser("att_test_admin", "att_admin@sums.edu.kh",
                    SecurityTestFixtures.ADMIN_PASS, adminRole, passwordEncoder);
            return userRepository.save(u);
        });

        lecturerUser = userRepository.findByUsername("att_test_lecturer").orElseGet(() -> {
            User u = TestDataFactory.createActiveUser("att_test_lecturer", "att_lec@sums.edu.kh",
                    SecurityTestFixtures.LECTURER_PASS, lecturerRole, passwordEncoder);
            return userRepository.save(u);
        });

        studentUser = userRepository.findByUsername("att_test_student").orElseGet(() -> {
            User u = TestDataFactory.createActiveUser("att_test_student", "att_stu@sums.edu.kh",
                    SecurityTestFixtures.STUDENT_PASS, studentRole, passwordEncoder);
            return userRepository.save(u);
        });
    }

    @Test
    void lecturerSessionFormRendersAndShowsRequiredSectionValidation() throws Exception {
        var lecturer = new CustomUserDetails(lecturerUser);
        mockMvc.perform(get("/lecturer/attendance/sessions/new").with(user(lecturer)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"/lecturer/attendance/sessions\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Choose a class section")));

        mockMvc.perform(post("/lecturer/attendance/sessions").with(user(lecturer)).with(csrf())
                        .param("sessionDate", "2026-12-21"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "classSectionId"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Class section is required")));
    }

    @Test
    void lecturerCanScheduleAndOpenTheNewAttendanceRoster() throws Exception {
        var course = courses.saveAndFlush(new com.sums.university.entity.Course(
                "TST-ATT-01", "Attendance test course", 3, "Testing", "Isolated fixture"));
        var section = sections.saveAndFlush(new com.sums.university.entity.ClassSection(
                course, "TST-ATT-SEC", lecturerUser, "2026/2027", "Semester I", 20, "Lab Test"));
        var lecturer = new CustomUserDetails(lecturerUser);
        var saved = mockMvc.perform(post("/lecturer/attendance/sessions").with(user(lecturer)).with(csrf())
                        .param("classSectionId", section.getId().toString())
                        .param("sessionDate", "2026-12-21").param("startTime", "08:00")
                        .param("endTime", "09:30").param("topic", "Verified class attendance"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/lecturer/attendance/sessions/*/mark"))
                .andReturn();
        mockMvc.perform(get(saved.getResponse().getRedirectedUrl()).with(user(lecturer)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Verified class attendance")));
    }

    @Autowired
    private com.sums.university.repository.CourseRepository courses;

    @Autowired
    private com.sums.university.repository.ClassSectionRepository sections;

    @Test
    @DisplayName("1. Unauthenticated request to /attendance redirects to login")
    void testUnauthenticatedAttendanceRedirects() throws Exception {
        mockMvc.perform(get("/attendance"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("2. Unauthenticated request to /admin/attendance redirects to login")
    void testUnauthenticatedAdminAttendanceRedirects() throws Exception {
        mockMvc.perform(get("/admin/attendance"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("3. Student accessing /admin/attendance is redirected to /access-denied or rejected with 403 on API")
    void testStudentDeniedAdminAttendance() throws Exception {
        mockMvc.perform(get("/admin/attendance")
                        .with(user(new CustomUserDetails(studentUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/attendance"));

        mockMvc.perform(get("/admin/attendance")
                        .with(user(new CustomUserDetails(studentUser)))
                        .header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("4. Lecturer accessing /admin/attendance is redirected to /access-denied or rejected with 403 on API")
    void testLecturerDeniedAdminAttendance() throws Exception {
        mockMvc.perform(get("/admin/attendance")
                        .with(user(new CustomUserDetails(lecturerUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/attendance"));

        mockMvc.perform(get("/admin/attendance")
                        .with(user(new CustomUserDetails(lecturerUser)))
                        .header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("5. Administrator accessing /admin/attendance is granted HTTP 200 OK")
    void testAdminGrantedAccess() throws Exception {
        mockMvc.perform(get("/admin/attendance")
                        .with(user(new CustomUserDetails(adminUser))))
                .andExpect(status().isOk())
                .andExpect(view().name("attendance/admin-dashboard"))
                .andExpect(model().attributeExists("overallSummary", "sessions"));
    }

    @Test
    @DisplayName("6. Student accessing /student/attendance is granted HTTP 200 OK")
    void testStudentGrantedAttendanceAccess() throws Exception {
        mockMvc.perform(get("/student/attendance")
                        .with(user(new CustomUserDetails(studentUser))))
                .andExpect(status().isOk())
                .andExpect(view().name("attendance/history"))
                .andExpect(model().attributeExists("summary", "history"));
    }

    @Test
    @DisplayName("7. Lecturer accessing /student/attendance is redirected to /access-denied or rejected with 403 on API")
    void testLecturerDeniedStudentAttendance() throws Exception {
        mockMvc.perform(get("/student/attendance")
                        .with(user(new CustomUserDetails(lecturerUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/student/attendance"));

        mockMvc.perform(get("/student/attendance")
                        .with(user(new CustomUserDetails(lecturerUser)))
                        .header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("8. Lecturer accessing /lecturer/attendance is granted HTTP 200 OK")
    void testLecturerGrantedAttendanceAccess() throws Exception {
        mockMvc.perform(get("/lecturer/attendance")
                        .with(user(new CustomUserDetails(lecturerUser))))
                .andExpect(status().isOk())
                .andExpect(view().name("attendance/lecturer-dashboard"))
                .andExpect(model().attributeExists("sections", "todaySessions"));
    }

    @Test
    @DisplayName("9. Student accessing /lecturer/attendance is redirected to /access-denied or rejected with 403 on API")
    void testStudentDeniedLecturerAttendance() throws Exception {
        mockMvc.perform(get("/lecturer/attendance")
                        .with(user(new CustomUserDetails(studentUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/attendance"));

        mockMvc.perform(get("/lecturer/attendance")
                        .with(user(new CustomUserDetails(studentUser)))
                        .header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("10. Missing CSRF token on POST is rejected with session-expired or access-denied")
    void testMissingCsrfOnCorrectionRejected() throws Exception {
        mockMvc.perform(post("/admin/attendance/corrections")
                        .with(user(new CustomUserDetails(adminUser)))
                        .param("recordId", "1")
                        .param("newStatus", "PRESENT")
                        .param("correctionReason", "Medical reason confirmed"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }

    @Test
    @DisplayName("11. Valid CSRF token on POST /admin/attendance/corrections is processed")
    void testValidCsrfOnCorrectionProcessed() throws Exception {
        mockMvc.perform(post("/admin/attendance/corrections")
                        .with(user(new CustomUserDetails(adminUser)))
                        .with(csrf())
                        .param("recordId", "999999")
                        .param("newStatus", "PRESENT")
                        .param("correctionReason", "Dean authorization letter #123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/attendance"));
    }

    @Test
    @DisplayName("12. Admin CSV export returns HTTP 200 OK with CSV Content-Type")
    void testAdminCsvExportAuthorized() throws Exception {
        mockMvc.perform(get("/admin/attendance/reports/export-csv")
                        .with(user(new CustomUserDetails(adminUser))))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".csv")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("text/csv")));
    }
}
