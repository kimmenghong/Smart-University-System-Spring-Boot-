package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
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
class AcademicReportSecurityTest {

        @Autowired
        private WebApplicationContext context;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private RoleRepository roleRepository;

        @Autowired
        private StudentRepository studentRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        private MockMvc mockMvc;

        private User adminUser;
        private User lecturerUser;
        private User studentUser;
        private Student studentProfile;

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
                                "admin_gpa_sec", "admin_gpa_sec@agu.edu.kh", "pass123", adminRole, passwordEncoder));

                lecturerUser = userRepository.save(TestDataFactory.createActiveUser(
                                "lec_gpa_sec", "lec_gpa_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder));

                studentProfile = new Student("AGU2026GPA", "SecAlice", "Johnson", "sec_alice@agu.edu.kh", "012345678");
                studentProfile = studentRepository.save(studentProfile);

                studentUser = TestDataFactory.createActiveUser(
                                "stu_gpa_sec", "stu_gpa_sec@agu.edu.kh", "pass123", studentRole, passwordEncoder);
                studentUser.setStudent(studentProfile);
                studentUser = userRepository.save(studentUser);
        }

        @Test
        @DisplayName("1. Student can access own academic records (/student/academic-records) -> 200 OK")
        void testStudentAccessOwnAcademicRecords() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(get("/student/academic-records").with(user(userDetails)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("academic/student-records"))
                                .andExpect(model().attributeExists("record"));
        }

        @Test
        @DisplayName("2. Student can access own academic reports menu (/student/academic-reports) -> 200 OK")
        void testStudentAccessOwnReportsMenu() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(get("/student/academic-reports").with(user(userDetails)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("academic/student-reports"))
                                .andExpect(model().attributeExists("record"));
        }

        @Test
        @DisplayName("3. Student can access transcript preview (/student/academic-reports/transcript-preview) -> 200 OK")
        void testStudentAccessTranscriptPreview() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(get("/student/academic-reports/transcript-preview").with(user(userDetails)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("academic/transcript-preview"))
                                .andExpect(model().attributeExists("transcript"));
        }

        @Test
        @DisplayName("4. Student is forbidden from campus GPA reports (/admin/academic-reports) -> 302/403")
        void testStudentForbiddenFromAdminReports() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(get("/admin/academic-reports").with(user(userDetails)))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/access-denied?uri=/admin/academic-reports"));

                mockMvc.perform(get("/admin/academic-reports").with(user(userDetails)).header("Accept",
                                "application/json"))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("5. Student is forbidden from grading policies (/admin/grading-policies) -> 302/403")
        void testStudentForbiddenFromGradingPolicies() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(get("/admin/grading-policies").with(user(userDetails)))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/access-denied?uri=/admin/grading-policies"));

                mockMvc.perform(get("/admin/grading-policies").with(user(userDetails)).header("Accept",
                                "application/json"))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("6. Student is forbidden from new policy form (/admin/grading-policies/new) -> 302/403")
        void testStudentForbiddenFromNewGradingPolicyForm() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(get("/admin/grading-policies/new").with(user(userDetails)))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/access-denied?uri=/admin/grading-policies/new"));
        }

        @Test
        @DisplayName("7. Student is forbidden from recalculating GPA snapshots (/admin/academic-reports/recalculate) -> 302/403")
        void testStudentForbiddenFromRecalculatingSnapshots() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(studentUser);

                mockMvc.perform(post("/admin/academic-reports/recalculate")
                                .with(user(userDetails))
                                .with(csrf()))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/access-denied?uri=/admin/academic-reports/recalculate"));
        }

        @Test
        @DisplayName("8. Lecturer can access assigned class academic analytics (/lecturer/academic-reports) -> 200 OK")
        void testLecturerAccessClassAnalytics() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

                mockMvc.perform(get("/lecturer/academic-reports").with(user(userDetails)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("academic/lecturer-reports"))
                                .andExpect(model().attributeExists("sectionStats"));
        }

        @Test
        @DisplayName("9. Administrator can access campus academic reports and grading policies -> 200 OK")
        void testAdminAccessCampusReportsAndPolicies() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(adminUser);

                mockMvc.perform(get("/admin/academic-reports").with(user(userDetails)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("academic/admin-reports"))
                                .andExpect(model().attributeExists("reports"));

                mockMvc.perform(get("/admin/grading-policies").with(user(userDetails)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("academic/grading-policies"))
                                .andExpect(model().attributeExists("policies"));
        }

        @Test
        @DisplayName("10. CSRF Protection: POST to /admin/academic-reports/recalculate without token is rejected -> 302 login")
        void testCsrfProtectionOnRecalculate() throws Exception {
                CustomUserDetails userDetails = new CustomUserDetails(adminUser);

                mockMvc.perform(post("/admin/academic-reports/recalculate")
                                .with(user(userDetails)))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/login?expired=true"));
        }
        @Autowired private com.sums.university.repository.CourseRepository reportCourses;
        @Autowired private com.sums.university.repository.ClassSectionRepository reportSections;
        @Autowired private com.sums.university.repository.CourseGradeSummaryRepository reportSummaries;

        private com.sums.university.entity.ClassSection assignedReportSection() {
                var course = reportCourses.save(new com.sums.university.entity.Course("P8-REPORT", "Report fixture", 3, "Fixture department", "Isolated fixture"));
                return reportSections.save(new com.sums.university.entity.ClassSection(course, "REPORT", lecturerUser, "2026/2027", "Semester II", 20, "Fixture room"));
        }

        @Test
        void assignedClassWithoutCalculatedGradesRendersHonestEmptyMetricsAndWorkingGradebookLink() throws Exception {
                var section = assignedReportSection();
                mockMvc.perform(get("/lecturer/academic-reports").with(user(new CustomUserDetails(lecturerUser))))
                        .andExpect(status().isOk())
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("Not available")))
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("/lecturer/grades/sections/" + section.getId())));
        }

        @Test
        void assignedClassWithCalculatedGradesRendersActualAverageAndDistribution() throws Exception {
                var section = assignedReportSection();
                var summary = new com.sums.university.entity.CourseGradeSummary();
                summary.setClassSection(section); summary.setStudent(studentProfile);
                summary.setFinalPercentage(new java.math.BigDecimal("85.00")); summary.setLetterGrade("A");
                summary.setGradePoints(new java.math.BigDecimal("4.00"));
                summary.setCalculationStatus(com.sums.university.entity.GradeCalculationStatus.CALCULATED);
                reportSummaries.saveAndFlush(summary);
                mockMvc.perform(get("/lecturer/academic-reports").with(user(new CustomUserDetails(lecturerUser))))
                        .andExpect(status().isOk())
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("85.00%")))
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("Grade Distribution Breakdown")))
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("/lecturer/grades/sections/" + section.getId())));
        }
}
