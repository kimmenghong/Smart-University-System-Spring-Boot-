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
class GradeControllerSecurityTest {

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
            return roleRepository.save(r);
        });

        Role lecturerRole = roleRepository.findByName(SecurityTestFixtures.ROLE_LECTURER).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_LECTURER);
            return roleRepository.save(r);
        });

        Role studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        adminUser = userRepository.save(TestDataFactory.createActiveUser(
                "admin_grade_sec", "admin_grade_sec@agu.edu.kh", "pass123", adminRole, passwordEncoder
        ));

        lecturerUser = userRepository.save(TestDataFactory.createActiveUser(
                "lec_grade_sec", "lec_grade_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        studentUser = userRepository.save(TestDataFactory.createActiveUser(
                "stu_grade_sec", "stu_grade_sec@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Administrator can access /admin/grades (200 OK)")
    void testAdminAccessAdminGrades() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        mockMvc.perform(get("/admin/grades").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("grades/admin-review"))
                .andExpect(model().attributeExists("reviewList", "stats", "courses", "lecturers"));
    }

    @Test
    @DisplayName("2. Student is forbidden from /admin/grades (302 to /access-denied or 403 API)")
    void testStudentForbiddenFromAdminGrades() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/admin/grades").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/grades"));

        mockMvc.perform(get("/admin/grades").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("3. Lecturer is forbidden from /admin/grades (302 to /access-denied or 403 API)")
    void testLecturerForbiddenFromAdminGrades() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/admin/grades").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/grades"));

        mockMvc.perform(get("/admin/grades").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("4. Unauthenticated user accessing /admin/grades redirects to /login")
    void testAnonymousAccessAdminGradesRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/grades"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("5. Lecturer can access /lecturer/grades (200 OK)")
    void testLecturerAccessLecturerGrades() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/lecturer/grades").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("grades/lecturer-sections"))
                .andExpect(model().attributeExists("sections"));
    }

    @Test
    @DisplayName("6. Student is forbidden from /lecturer/grades (302 to /access-denied or 403 API)")
    void testStudentForbiddenFromLecturerGrades() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/lecturer/grades").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/grades"));

        mockMvc.perform(get("/lecturer/grades").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7. Student can access /student/grades (200 OK)")
    void testStudentAccessStudentGrades() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/student/grades").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("grades/student-results"))
                .andExpect(model().attributeExists("courseGrades", "gpaResult"));
    }

    @Test
    @DisplayName("8. CSRF Protection: POST to /admin/grades/1/approve without token is rejected")
    void testAdminApproveWithoutCsrfRejected() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        mockMvc.perform(post("/admin/grades/1/approve")
                .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }

    @Test
    @DisplayName("9. CSRF Protection: POST to /lecturer/grades/sections/1/submit without token is rejected")
    void testLecturerSubmitWithoutCsrfRejected() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(post("/lecturer/grades/sections/1/submit")
                .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }

    @Test
    @DisplayName("10. Student IDOR Protection: Viewing unpublished course grade directly returns error or access denied")
    void testStudentViewingUnpublishedCourseGradeBlocked() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        // Attempting to access non-enrolled or unpublished course 9999
        mockMvc.perform(get("/student/grades/courses/9999").with(user(userDetails)))
                .andExpect(status().is3xxRedirection());
    }
    @Autowired private com.sums.university.repository.StudentRepository viewStudents;
    @Autowired private com.sums.university.repository.CourseRepository viewCourses;
    @Autowired private com.sums.university.repository.ClassSectionRepository viewSections;
    @Autowired private com.sums.university.repository.EnrollmentRepository viewEnrollments;
    @Autowired private com.sums.university.repository.CourseGradeSummaryRepository viewSummaries;
    @Autowired private com.sums.university.repository.GradePublicationRepository viewPublications;

    private com.sums.university.entity.Student linkedGradeStudent() {
        var profile = viewStudents.save(new com.sums.university.entity.Student("P8-GRADE", "Fixture", "Student", "p8-grade@example.test", "000000000"));
        studentUser.setStudent(profile); userRepository.saveAndFlush(studentUser);
        return profile;
    }

    @Test
    void linkedStudentWithNoPublishedGradesRendersUnavailableRatherThanInventedZeroGpa() throws Exception {
        linkedGradeStudent();
        mockMvc.perform(get("/student/grades").with(user(new CustomUserDetails(studentUser))))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsStringIgnoringCase("Not available")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No grades have been officially published")));
    }

    @Test
    void linkedStudentWithPublishedResultRendersEarnedCreditsAndGradeDetails() throws Exception {
        var profile = linkedGradeStudent();
        var course = viewCourses.save(new com.sums.university.entity.Course("P8-PUBLISHED", "Published fixture course", 3, "Fixture department", "Isolated fixture"));
        var section = viewSections.save(new com.sums.university.entity.ClassSection(course, "PUB", lecturerUser, "2026/2027", "Semester II", 20, "Fixture room"));
        viewEnrollments.save(new com.sums.university.entity.Enrollment(profile, section, com.sums.university.entity.EnrollmentStatus.ENROLLED));
        viewSummaries.save(new com.sums.university.entity.CourseGradeSummary(section, profile, new java.math.BigDecimal("85.00"), "A", new java.math.BigDecimal("4.00"), com.sums.university.entity.GradeCalculationStatus.CALCULATED));
        viewPublications.saveAndFlush(new com.sums.university.entity.GradePublication(section, adminUser.getUsername(), com.sums.university.entity.PublicationStatus.PUBLISHED));
        mockMvc.perform(get("/student/grades").with(user(new CustomUserDetails(studentUser))))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Published fixture course")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("85.00%")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/student/grades/courses/" + section.getId())));
    }
}
