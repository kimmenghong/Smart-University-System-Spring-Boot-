package com.sums.university.security;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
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
class StudentOwnershipTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AcademicAccessService academicAccessService;

    private MockMvc mockMvc;

    private Student studentA;
    private Student studentB;
    private User userStudentA;
    private User userStudentB;
    private User userUnlinked;
    private Role studentRole;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        // Create Student A
        studentA = studentRepository.save(TestDataFactory.createStudent(
                "STU-OWN-A", "Alice", "Anderson", "alice@agu.edu.kh", "012111111"
        ));
        userStudentA = userRepository.save(TestDataFactory.createStudentUser(
                "student_alice", "alice@agu.edu.kh", "pass123", studentRole, studentA, passwordEncoder
        ));

        // Create Student B
        studentB = studentRepository.save(TestDataFactory.createStudent(
                "STU-OWN-B", "Bob", "Baker", "bob@agu.edu.kh", "012222222"
        ));
        userStudentB = userRepository.save(TestDataFactory.createStudentUser(
                "student_bob", "bob@agu.edu.kh", "pass123", studentRole, studentB, passwordEncoder
        ));

        // Create Unlinked Student User
        userUnlinked = userRepository.save(TestDataFactory.createActiveUser(
                "student_unlinked", "unlinked@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Student A views their own profile successfully")
    void testStudentAViewsOwnProfile() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(get("/students/" + studentA.getId()).with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("students/details"))
                .andExpect(model().attributeExists("student"));
    }

    @Test
    @DisplayName("2. Student A attempts to view Student B's profile (IDOR blocked)")
    void testStudentAAttemptsToViewStudentBProfile() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(get("/students/" + studentB.getId()).with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + studentB.getId()));
    }

    @Test
    @DisplayName("3. Student A API request to Student B profile returns 403 Forbidden")
    void testStudentAAttemptsToViewStudentBProfileApi() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(get("/students/" + studentB.getId())
                .with(user(userDetails))
                .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("4. Student A attempts to view grades module (General access granted, but ownership on personal queries)")
    void testStudentAGradesAccess() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(get("/grades").with(user(userDetails)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("5. Student A attempts to access admin-only enrollments module (Blocked)")
    void testStudentAEnrollmentAccessBlocked() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(get("/enrollments").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/enrollments"));
    }

    @Test
    @DisplayName("6. Student A attempts to update Student B's record (POST /students/{id} blocked)")
    void testStudentAAttemptsToUpdateStudentB() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(post("/students/" + studentB.getId())
                .with(user(userDetails))
                .with(csrf())
                .param("studentCode", "STU-OWN-B")
                .param("firstName", "HackedName")
                .param("lastName", "HackedLast")
                .param("email", "hacked@agu.edu.kh")
                .param("phone", "099999999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + studentB.getId()));
    }

    @Test
    @DisplayName("7. Student A attempts to delete Student B's record (POST /students/{id}/delete blocked)")
    void testStudentAAttemptsToDeleteStudentB() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(post("/students/" + studentB.getId() + "/delete")
                .with(user(userDetails))
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + studentB.getId() + "/delete"));
    }

    @Test
    @DisplayName("8. Student A attempts to view full students list (Blocked)")
    void testStudentAAttemptsToViewStudentDirectory() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userStudentA);

        mockMvc.perform(get("/students").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students"));
    }

    @Test
    @DisplayName("9. Unlinked student account cannot view any student profile")
    void testUnlinkedStudentCannotAccessProfiles() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(userUnlinked);

        mockMvc.perform(get("/students/" + studentA.getId()).with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + studentA.getId()));

        mockMvc.perform(get("/students/" + studentB.getId()).with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + studentB.getId()));
    }

    @Test
    @DisplayName("10. Service-level ownership evaluation verifies Student A access and blocks Student B")
    void testServiceLevelOwnershipVerification() {
        CustomUserDetails userDetailsA = new CustomUserDetails(userStudentA);
        var authA = SecurityTestFixtures.createAuthentication(userDetailsA);

        // Student A can view their own record
        assertTrue(academicAccessService.canViewStudent(authA, studentA.getId()));

        // Student A cannot view Student B's record
        assertFalse(academicAccessService.canViewStudent(authA, studentB.getId()));

        // Student A cannot edit any student record
        assertFalse(academicAccessService.canEditStudent(authA, studentA.getId()));
        assertFalse(academicAccessService.canEditStudent(authA, studentB.getId()));

        // Unlinked student cannot view either record
        CustomUserDetails userDetailsUnlinked = new CustomUserDetails(userUnlinked);
        var authUnlinked = SecurityTestFixtures.createAuthentication(userDetailsUnlinked);
        assertFalse(academicAccessService.canViewStudent(authUnlinked, studentA.getId()));
        assertFalse(academicAccessService.canViewStudent(authUnlinked, studentB.getId()));
    }
}
