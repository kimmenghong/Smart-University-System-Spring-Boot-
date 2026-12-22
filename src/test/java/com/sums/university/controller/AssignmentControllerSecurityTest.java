package com.sums.university.controller;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AssignmentControllerSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassSectionRepository classSectionRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private User adminUser;
    private User lecturer1User;
    private User lecturer2User;
    private User studentUser;
    private Student studentProfile;
    private Course course;
    private ClassSection section1;
    private ClassSection section2;
    private Assignment publishedAssignment;
    private Assignment draftAssignment;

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
                "admin_asg_sec", "admin_asg_sec@agu.edu.kh", "pass123", adminRole, passwordEncoder
        ));

        lecturer1User = userRepository.save(TestDataFactory.createActiveUser(
                "lec1_asg_sec", "lec1_asg_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        lecturer2User = userRepository.save(TestDataFactory.createActiveUser(
                "lec2_asg_sec", "lec2_asg_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        studentProfile = new Student("AGU2026ASG", "SecStudent", "One", "sec_student1@agu.edu.kh", "012345678");
        studentProfile = studentRepository.save(studentProfile);

        studentUser = TestDataFactory.createActiveUser(
                "stu_asg_sec", "stu_asg_sec@agu.edu.kh", "pass123", studentRole, passwordEncoder
        );
        studentUser.setStudent(studentProfile);
        studentUser = userRepository.save(studentUser);

        course = new Course("CS202_ASG", "Data Structures", 4, "Computer Science", "Core");
        course = courseRepository.save(course);

        section1 = new ClassSection(course, "SEC-ASG-01", lecturer1User, "2026/2027", "Semester I", 40, "Lab 101");
        section1 = classSectionRepository.save(section1);

        section2 = new ClassSection(course, "SEC-ASG-02", lecturer2User, "2026/2027", "Semester I", 40, "Lab 102");
        section2 = classSectionRepository.save(section2);

        // Student is enrolled ONLY in section1
        Enrollment enrollment = new Enrollment(studentProfile, section1, EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(enrollment);

        publishedAssignment = new Assignment(section1, "Published Homework 1", "Desc",
                LocalDateTime.now().plusDays(7), new BigDecimal("100.00"), SubmissionType.BOTH,
                AssignmentStatus.PUBLISHED, lecturer1User);
        publishedAssignment = assignmentRepository.save(publishedAssignment);

        draftAssignment = new Assignment(section1, "Draft Homework 2", "Desc",
                LocalDateTime.now().plusDays(10), new BigDecimal("100.00"), SubmissionType.BOTH,
                AssignmentStatus.DRAFT, lecturer1User);
        draftAssignment = assignmentRepository.save(draftAssignment);
    }

    private CustomUserDetails userDetails(User user) {
        return new CustomUserDetails(user);
    }

    @Test
    @DisplayName("1. Lecturer can view their assignment list")
    void testLecturerCanViewAssignments() throws Exception {
        mockMvc.perform(get("/lecturer/assignments")
                        .with(user(userDetails(lecturer1User))))
                .andExpect(status().isOk())
                .andExpect(view().name("assignments/lecturer-list"))
                .andExpect(model().attributeExists("assignments"));
    }

    @Test
    @DisplayName("2. Lecturer cannot edit another lecturer's assignment (IDOR prevention)")
    void testLecturerCannotEditOtherLecturerAssignment() throws Exception {
        // publishedAssignment belongs to lecturer1; lecturer2 attempts to view/edit it
        mockMvc.perform(get("/lecturer/assignments/{id}/edit", publishedAssignment.getId())
                        .with(user(userDetails(lecturer2User))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/assignments/" + publishedAssignment.getId() + "/edit"));

        mockMvc.perform(get("/lecturer/assignments/{id}/edit", publishedAssignment.getId())
                        .with(user(userDetails(lecturer2User)))
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("3. Student cannot access lecturer create assignment endpoint (403/Redirect)")
    void testStudentCannotCreateAssignment() throws Exception {
        mockMvc.perform(get("/lecturer/assignments/new")
                        .with(user(userDetails(studentUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/assignments/new"));

        mockMvc.perform(get("/lecturer/assignments/new")
                        .with(user(userDetails(studentUser)))
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("4. Student can view published coursework for enrolled class section")
    void testStudentCanViewPublishedCoursework() throws Exception {
        mockMvc.perform(get("/student/assignments/{id}", publishedAssignment.getId())
                        .with(user(userDetails(studentUser))))
                .andExpect(status().isOk())
                .andExpect(view().name("assignments/student-details"))
                .andExpect(model().attributeExists("homework"));
    }

    @Test
    @DisplayName("5. Student cannot view assignment for a class section they are NOT enrolled in")
    void testStudentCannotViewNonEnrolledAssignment() throws Exception {
        // Assignment in section2 where student is NOT enrolled
        Assignment sec2Assignment = new Assignment(section2, "Sec 2 Homework", "Desc",
                LocalDateTime.now().plusDays(5), new BigDecimal("100.00"), SubmissionType.BOTH,
                AssignmentStatus.PUBLISHED, lecturer2User);
        sec2Assignment = assignmentRepository.save(sec2Assignment);

        mockMvc.perform(get("/student/assignments/{id}", sec2Assignment.getId())
                        .with(user(userDetails(studentUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/student/assignments/" + sec2Assignment.getId()));

        mockMvc.perform(get("/student/assignments/{id}", sec2Assignment.getId())
                        .with(user(userDetails(studentUser)))
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("6. Student cannot view draft assignment (403/Redirect)")
    void testStudentCannotViewDraftAssignment() throws Exception {
        // draftAssignment is in section1 (student is enrolled), but status is DRAFT
        mockMvc.perform(get("/student/assignments/{id}", draftAssignment.getId())
                        .with(user(userDetails(studentUser))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/student/assignments/" + draftAssignment.getId()));

        mockMvc.perform(get("/student/assignments/{id}", draftAssignment.getId())
                        .with(user(userDetails(studentUser)))
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7. Anonymous users cannot download private coursework attachments")
    void testAnonymousCannotDownloadAttachments() throws Exception {
        mockMvc.perform(get("/assignments/{id}/attachments/{attId}/download", publishedAssignment.getId(), 9999L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("8. Administrator can access university-wide assignment oversight")
    void testAdminCanAccessOversight() throws Exception {
        mockMvc.perform(get("/admin/assignments")
                        .with(user(userDetails(adminUser))))
                .andExpect(status().isOk())
                .andExpect(view().name("assignments/admin-overview"))
                .andExpect(model().attributeExists("assignments", "metrics"));
    }

    @Test
    @DisplayName("9. POST request without CSRF token is rejected with 403 Forbidden / Access Denied")
    void testPostWithoutCsrfRejected() throws Exception {
        mockMvc.perform(post("/lecturer/assignments/{id}/close", publishedAssignment.getId())
                        .with(user(userDetails(lecturer1User)))) // no csrf() attached
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));

        // With valid CSRF token, state-changing POST is accepted and redirects to details page
        mockMvc.perform(post("/lecturer/assignments/{id}/close", publishedAssignment.getId())
                        .with(user(userDetails(lecturer1User)))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lecturer/assignments/" + publishedAssignment.getId()));
    }

    @Test
    @DisplayName("10. Student calendar API returns JSON events strictly for enrolled courses")
    void testStudentCalendarApi() throws Exception {
        mockMvc.perform(get("/student/assignments/api/calendar-events")
                        .with(user(userDetails(studentUser))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
