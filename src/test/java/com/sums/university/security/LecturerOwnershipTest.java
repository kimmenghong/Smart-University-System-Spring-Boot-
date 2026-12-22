package com.sums.university.security;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LecturerOwnershipTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AcademicAccessService academicAccessService;

    @Autowired private com.sums.university.repository.CourseRepository courses;
    @Autowired private com.sums.university.repository.ClassSectionRepository sections;
    private Long assignedSectionId;
    private MockMvc mockMvc;

    private User lecturerA;
    private User lecturerB;
    private User studentUser;
    private Role lecturerRole;
    private Role studentRole;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        lecturerRole = roleRepository.findByName(SecurityTestFixtures.ROLE_LECTURER).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_LECTURER);
            return roleRepository.save(r);
        });

        studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        lecturerA = userRepository.save(TestDataFactory.createActiveUser(
                "dr_lecturer_a", "lecturer_a@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        lecturerB = userRepository.save(TestDataFactory.createActiveUser(
                "dr_lecturer_b", "lecturer_b@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        var course = courses.save(new com.sums.university.entity.Course("OWN-STEP10", "Ownership", 3, "Test Department", "Fixture"));
        assignedSectionId = sections.save(new com.sums.university.entity.ClassSection(course, "OWN", lecturerA, "2026/2027", "Semester II", 30, "Test Room")).getId();

        studentUser = userRepository.save(TestDataFactory.createActiveUser(
                "student_test", "student_test@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Lecturer A accesses Lecturer Dashboard /lecturer/dashboard")
    void testLecturerAAccessesDashboard() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerA);

        mockMvc.perform(get("/lecturer/dashboard").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/dashboard"))
                .andExpect(model().attributeExists("lecturerName"));
    }

    @Test
    @DisplayName("2. Lecturer A accesses assigned classes route /lecturer/classes")
    void testLecturerAAccessesClasses() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerA);

        mockMvc.perform(get("/lecturer/classes").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/classes"));
    }

    @Test
    @DisplayName("3. Lecturer A cannot access Admin User Management /admin/accounts")
    void testLecturerCannotAccessAdminAccounts() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerA);

        mockMvc.perform(get("/admin/accounts").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/accounts"));
    }

    @Test
    @DisplayName("4. Lecturer A cannot access create lecturer form /admin/accounts/create-lecturer")
    void testLecturerCannotCreateLecturerAccount() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerA);

        mockMvc.perform(get("/admin/accounts/create-lecturer").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/accounts/create-lecturer"));
    }

    @Test
    @DisplayName("5. Lecturer A cannot delete students (POST /students/{id}/delete blocked)")
    void testLecturerCannotDeleteStudent() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerA);

        mockMvc.perform(post("/students/100/delete")
                .with(user(userDetails))
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/100/delete"));
    }

    @Test
    @DisplayName("6. Service check verifies Lecturer is authorized for grade entry while Student is blocked")
    void testLecturerGradeEntryAuthorization() {
        CustomUserDetails lecturerDetails = new CustomUserDetails(lecturerA);
        var lecturerAuth = SecurityTestFixtures.createAuthentication(lecturerDetails);

        CustomUserDetails studentDetails = new CustomUserDetails(studentUser);
        var studentAuth = SecurityTestFixtures.createAuthentication(studentDetails);

        // Lecturer has grade entry authority
        assertTrue(academicAccessService.canUpdateGrades(lecturerAuth, assignedSectionId));

        // Student is strictly blocked from grade entry
        assertFalse(academicAccessService.canUpdateGrades(studentAuth, assignedSectionId));
    }

    @Test
    @DisplayName("7. Service check verifies Lecturer is authorized for attendance while Student is blocked")
    void testLecturerAttendanceAuthorization() {
        CustomUserDetails lecturerDetails = new CustomUserDetails(lecturerA);
        var lecturerAuth = SecurityTestFixtures.createAuthentication(lecturerDetails);

        CustomUserDetails studentDetails = new CustomUserDetails(studentUser);
        var studentAuth = SecurityTestFixtures.createAuthentication(studentDetails);

        // Lecturer has attendance update authority
        assertTrue(academicAccessService.canUpdateAttendance(lecturerAuth, assignedSectionId));

        // Student is strictly blocked from attendance update
        assertFalse(academicAccessService.canUpdateAttendance(studentAuth, assignedSectionId));
    }

    @Test
    @DisplayName("8. Service check verifies Lecturer cannot edit or delete student base profiles")
    void testLecturerCannotEditOrDeleteStudentProfiles() {
        CustomUserDetails lecturerDetails = new CustomUserDetails(lecturerA);
        var lecturerAuth = SecurityTestFixtures.createAuthentication(lecturerDetails);

        assertFalse(academicAccessService.canEditStudent(lecturerAuth, 10L));
        assertFalse(academicAccessService.canDeleteStudent(lecturerAuth, 10L));
    }

    @Test
    @DisplayName("9. API access to /admin/accounts by Lecturer returns 403 Forbidden")
    void testLecturerAdminAccountsApiForbidden() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerA);

        mockMvc.perform(get("/admin/accounts")
                .with(user(userDetails))
                .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
