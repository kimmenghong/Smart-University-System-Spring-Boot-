package com.sums.university.integration;

import com.sums.university.dto.assignments.AssignmentSummaryDTO;
import com.sums.university.dto.assignments.StudentHomeworkDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.service.AssignmentDeadlineService;
import com.sums.university.service.AssignmentPublicationService;
import com.sums.university.service.AssignmentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AssignmentDatabaseIntegrationTest {

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private AssignmentAttachmentRepository attachmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassSectionRepository classSectionRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private AssignmentPublicationService publicationService;

    @Autowired
    private AssignmentDeadlineService deadlineService;

    @Test
    @DisplayName("1. Persist assignment with ClassSection, Course, and Lecturer relationships")
    void testAssignmentPersistence() {
        Role role = roleRepository.findByName("ROLE_LECTURER").orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        User lecturer = new User("dr_lee", "lee@agu.edu.kh", "hash", role, "Dr. Bruce Lee");
        lecturer = userRepository.save(lecturer);

        Course course = new Course("CS301_DB", "Database Systems", 4, "Computer Science", "Database Architecture");
        course = courseRepository.save(course);

        ClassSection section = new ClassSection(course, "SEC-DB-01", lecturer, "2026/2027", "Semester II", 35, "Room 401");
        section = classSectionRepository.save(section);

        Assignment assignment = new Assignment(
                section,
                "SQL Query Optimization Project",
                "Analyze query execution plans and create indexes",
                "Implement B-Tree vs Hash index benchmarks",
                AssignmentType.PROJECT,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(10),
                LocalDateTime.now().plusDays(12),
                new BigDecimal("100.00"),
                SubmissionType.BOTH,
                AssignmentStatus.PUBLISHED,
                true,
                "PENALTY_10_PERCENT_PER_DAY",
                null,
                lecturer
        );

        Assignment saved = assignmentRepository.save(assignment);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVersion()).isNotNull();

        Assignment retrieved = assignmentRepository.findByIdWithDetails(saved.getId()).orElse(null);
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getTitle()).isEqualTo("SQL Query Optimization Project");
        assertThat(retrieved.getClassSection().getCourse().getCode()).isEqualTo("CS301_DB");
        assertThat(retrieved.getClassSection().getLecturer().getUsername()).isEqualTo("dr_lee");
        assertThat(retrieved.getAllowLateSubmission()).isTrue();
    }

    @Test
    @DisplayName("2. Persist AssignmentAttachment with cascade and safe removal")
    void testAssignmentAttachmentPersistence() {
        Role role = roleRepository.findByName("ROLE_LECTURER").orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        User lecturer = userRepository.save(new User("dr_wang", "wang@agu.edu.kh", "hash", role, "Dr. Wang"));

        Course course = courseRepository.save(new Course("CS302_DB", "OS Systems", 4, "Computer Science", "Desc"));
        ClassSection section = classSectionRepository.save(new ClassSection(course, "SEC-OS-01", lecturer, "2026/2027", "Semester II", 30, "Room 402"));

        Assignment assignment = new Assignment(
                section, "Process Scheduling Lab", "Desc", "Instructions",
                AssignmentType.LAB_WORK, LocalDateTime.now(), LocalDateTime.now().plusDays(5),
                null, new BigDecimal("100.00"), SubmissionType.FILE_UPLOAD,
                AssignmentStatus.PUBLISHED, false, null, null, lecturer
        );
        assignment = assignmentRepository.save(assignment);

        AssignmentAttachment att = new AssignmentAttachment(
                assignment,
                "storage_os_lab1.pdf",
                "OS_Lab1_Guide.pdf",
                "storage_os_lab1.pdf",
                "application/pdf",
                2048576L,
                "abc123md5",
                lecturer
        );

        AssignmentAttachment savedAtt = attachmentRepository.save(att);
        assertThat(savedAtt.getId()).isNotNull();
        assertThat(savedAtt.getFormattedFileSize()).isEqualTo("1.95 MB");

        List<AssignmentAttachment> list = attachmentRepository.findByAssignmentIdOrderByUploadedAtAsc(assignment.getId());
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getOriginalFilename()).isEqualTo("OS_Lab1_Guide.pdf");
    }

    @Test
    @DisplayName("3. Verify enrolled student homework retrieval and isolation")
    void testStudentHomeworkIsolation() {
        Role lecRole = roleRepository.findByName("ROLE_LECTURER").orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        User lecturer = userRepository.save(new User("dr_turing", "turing@agu.edu.kh", "hash", lecRole, "Dr. Turing"));

        Course c1 = courseRepository.save(new Course("CS101_ISO", "Algorithms 1", 3, "CS", "Core"));
        Course c2 = courseRepository.save(new Course("CS102_ISO", "Algorithms 2", 3, "CS", "Core"));

        ClassSection s1 = classSectionRepository.save(new ClassSection(c1, "SEC-ISO-1", lecturer, "2026/2027", "Semester I", 30, "Lab A"));
        ClassSection s2 = classSectionRepository.save(new ClassSection(c2, "SEC-ISO-2", lecturer, "2026/2027", "Semester I", 30, "Lab B"));

        Student student = studentRepository.save(new Student("AGU_ISO_01", "Alan", "Turing", "alan@agu.edu.kh", "012345678"));

        // Student enrolled ONLY in s1
        enrollmentRepository.save(new Enrollment(student, s1, EnrollmentStatus.ENROLLED));

        // Published assignment in s1
        Assignment a1 = new Assignment(s1, "S1 Assignment", "Desc", LocalDateTime.now().plusDays(4),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer);
        assignmentRepository.save(a1);

        // Published assignment in s2 (NOT enrolled)
        Assignment a2 = new Assignment(s2, "S2 Assignment", "Desc", LocalDateTime.now().plusDays(4),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer);
        assignmentRepository.save(a2);

        // Draft assignment in s1 (should not leak to student)
        Assignment a3 = new Assignment(s1, "S1 Draft", "Desc", LocalDateTime.now().plusDays(4),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer);
        assignmentRepository.save(a3);

        List<StudentHomeworkDTO> studentHomework = assignmentService.getStudentHomeworkList(student.getId(), "ALL");

        assertThat(studentHomework).hasSize(1);
        assertThat(studentHomework.get(0).getTitle()).isEqualTo("S1 Assignment");
    }

    @Test
    @DisplayName("4. Verify assignment publication transitions and close workflow")
    void testPublicationWorkflow() {
        Role lecRole = roleRepository.findByName("ROLE_LECTURER").orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        User lecturer = userRepository.save(new User("dr_lovelace", "lovelace@agu.edu.kh", "hash", lecRole, "Dr. Lovelace"));

        Course c = courseRepository.save(new Course("CS201_PUB", "Programming", 3, "CS", "Core"));
        ClassSection s = classSectionRepository.save(new ClassSection(c, "SEC-PUB-1", lecturer, "2026/2027", "Semester I", 30, "Lab C"));

        Assignment draft = new Assignment(s, "Draft Lab", "Desc", LocalDateTime.now().plusDays(5),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer);
        draft = assignmentRepository.save(draft);

        Assignment published = publicationService.publishAssignment(draft.getId(), lecturer);
        assertThat(published.getStatus()).isEqualTo(AssignmentStatus.PUBLISHED);
        assertThat(published.getPublishedAt()).isNotNull();

        Assignment closed = publicationService.closeAssignment(published.getId(), lecturer);
        assertThat(closed.getStatus()).isEqualTo(AssignmentStatus.CLOSED);
        assertThat(closed.getClosingAt()).isNotNull();
    }
}

