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
class SubmissionControllerSecurityTest {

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
    private AssignmentSubmissionRepository submissionRepository;

    @Autowired
    private AssignmentSubmissionAttemptRepository attemptRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private User adminUser;
    private User lecturer1User;
    private User lecturer2User;
    private User student1User;
    private Student student1Profile;
    private User student2User;
    private Student student2Profile;

    private Assignment publishedAssignment;
    private AssignmentSubmission student1Submission;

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
                "admin_sub_sec", "admin_sub_sec@agu.edu.kh", "pass123", adminRole, passwordEncoder
        ));

        lecturer1User = userRepository.save(TestDataFactory.createActiveUser(
                "lec1_sub_sec", "lec1_sub_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        lecturer2User = userRepository.save(TestDataFactory.createActiveUser(
                "lec2_sub_sec", "lec2_sub_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        student1Profile = new Student("AGU2026SUB1", "SecStudent", "One", "sec_sub1@agu.edu.kh", "012345678");
        student1Profile = studentRepository.save(student1Profile);

        student1User = TestDataFactory.createActiveUser(
                "stu1_sub_sec", "stu1_sub_sec@agu.edu.kh", "pass123", studentRole, passwordEncoder
        );
        student1User.setStudent(student1Profile);
        student1User = userRepository.save(student1User);

        student2Profile = new Student("AGU2026SUB2", "SecStudent", "Two", "sec_sub2@agu.edu.kh", "012345679");
        student2Profile = studentRepository.save(student2Profile);

        student2User = TestDataFactory.createActiveUser(
                "stu2_sub_sec", "stu2_sub_sec@agu.edu.kh", "pass123", studentRole, passwordEncoder
        );
        student2User.setStudent(student2Profile);
        student2User = userRepository.save(student2User);

        Course course = courseRepository.save(new Course("SUB101", "Security Engineering", 3, "Cybersecurity", "Desc"));

        ClassSection section1 = new ClassSection();
        section1.setCourse(course);
        section1.setSectionCode("SEC-SUB-01");
        section1.setLecturer(lecturer1User);
        section1 = classSectionRepository.save(section1);

        // Student 1 is enrolled in section1
        Enrollment enrollment = new Enrollment(student1Profile, section1, EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(enrollment);

        publishedAssignment = new Assignment();
        publishedAssignment.setTitle("Vulnerability Assessment Lab");
        publishedAssignment.setClassSection(section1);
        publishedAssignment.setStatus(AssignmentStatus.PUBLISHED);
        publishedAssignment.setSubmissionType(SubmissionType.ONLINE_TEXT);
        publishedAssignment.setMaxScore(BigDecimal.valueOf(100));
        publishedAssignment.setDueAt(LocalDateTime.now().plusDays(5));
        publishedAssignment = assignmentRepository.save(publishedAssignment);

        student1Submission = new AssignmentSubmission();
        student1Submission.setAssignment(publishedAssignment);
        student1Submission.setStudent(student1Profile);
        student1Submission.setSubmissionText("Security audit report");
        student1Submission.setStatus(SubmissionStatus.SUBMITTED);
        student1Submission.setCurrentAttemptNumber(1);
        student1Submission = submissionRepository.save(student1Submission);

        AssignmentSubmissionAttempt attempt = new AssignmentSubmissionAttempt(
                student1Submission, 1, "Security audit report", LocalDateTime.now(),
                publishedAssignment.getDueAt(), false, SubmissionAttemptStatus.SUBMITTED
        );
        attempt = attemptRepository.save(attempt);
        student1Submission.addAttempt(attempt);
        student1Submission = submissionRepository.save(student1Submission);
    }

    @Test
    @DisplayName("1. Enrolled Student can access submission form")
    void testEnrolledStudentCanAccessSubmissionForm() throws Exception {
        CustomUserDetails details = new CustomUserDetails(student1User);
        mockMvc.perform(get("/student/assignments/" + publishedAssignment.getId() + "/submit")
                        .with(user(details)))
                .andExpect(status().isOk())
                .andExpect(view().name("submissions/student-submit"));
    }

    @Test
    @DisplayName("2. Student not enrolled is redirected/denied access to submit")
    void testUnenrolledStudentDenied() throws Exception {
        CustomUserDetails details = new CustomUserDetails(student2User); // Student 2 not enrolled
        mockMvc.perform(get("/student/assignments/" + publishedAssignment.getId() + "/submit")
                        .with(user(details)))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("3. Anonymous user accessing student submissions is redirected to login")
    void testAnonymousUserRedirected() throws Exception {
        mockMvc.perform(get("/student/submissions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("4. POST without CSRF token is rejected (redirects to login)")
    void testPostWithoutCsrfRejected() throws Exception {
        CustomUserDetails details = new CustomUserDetails(student1User);
        mockMvc.perform(post("/student/assignments/" + publishedAssignment.getId() + "/submit")
                        .with(user(details))
                        .param("assignmentId", publishedAssignment.getId().toString())
                        .param("submissionText", "My response"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }

    @Test
    @DisplayName("5. Student 1 can view own submission details")
    void testStudentCanViewOwnSubmission() throws Exception {
        CustomUserDetails details = new CustomUserDetails(student1User);
        mockMvc.perform(get("/student/submissions/" + student1Submission.getId())
                        .with(user(details)))
                .andExpect(status().isOk())
                .andExpect(view().name("submissions/student-details"));
    }

    @Test
    @DisplayName("6. Student 2 cannot view Student 1 submission (IDOR protection)")
    void testStudentCannotViewOtherStudentSubmission() throws Exception {
        CustomUserDetails details = new CustomUserDetails(student2User);
        mockMvc.perform(get("/student/submissions/" + student1Submission.getId())
                        .with(user(details)))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("7. Lecturer of class section can view submission review")
    void testAssignedLecturerCanViewReview() throws Exception {
        CustomUserDetails details = new CustomUserDetails(lecturer1User);
        mockMvc.perform(get("/lecturer/submissions/" + student1Submission.getId())
                        .with(user(details)))
                .andExpect(status().isOk())
                .andExpect(view().name("submissions/lecturer-review"));
    }

    @Test
    @DisplayName("8. Unrelated Lecturer cannot review submission of another class")
    void testUnrelatedLecturerDeniedReview() throws Exception {
        CustomUserDetails details = new CustomUserDetails(lecturer2User);
        mockMvc.perform(get("/lecturer/submissions/" + student1Submission.getId())
                        .with(user(details)))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("9. Student cannot access lecturer review screen")
    void testStudentCannotAccessLecturerReview() throws Exception {
        CustomUserDetails details = new CustomUserDetails(student1User);
        mockMvc.perform(get("/lecturer/submissions/" + student1Submission.getId())
                        .with(user(details)))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("10. Admin can view institutional submissions oversight")
    void testAdminCanViewSubmissionsOverview() throws Exception {
        CustomUserDetails details = new CustomUserDetails(adminUser);
        mockMvc.perform(get("/admin/submissions")
                        .with(user(details)))
                .andExpect(status().isOk())
                .andExpect(view().name("submissions/admin-overview"));
    }
}
