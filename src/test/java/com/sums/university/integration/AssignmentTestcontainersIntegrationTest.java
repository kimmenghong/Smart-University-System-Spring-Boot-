package com.sums.university.integration;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Transactional
class AssignmentTestcontainersIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("sums_assignment_test_db")
            .withUsername("test_user")
            .withPassword("test_password");

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private AssignmentAttachmentRepository attachmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassSectionRepository classSectionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("1. Verify Assignment & Attachment MySQL persistence via Testcontainers")
    void testAssignmentPersistenceOnMySQL() {
        Role role = roleRepository.findByName("ROLE_LECTURER").orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        User lecturer = userRepository.save(new User("prof_tc", "tc@agu.edu.kh", "hash", role, "Prof. Testcontainers"));

        Course course = courseRepository.save(new Course("CS999_TC", "Distributed Systems", 4, "Computer Science", "Desc"));
        ClassSection section = classSectionRepository.save(new ClassSection(course, "SEC-TC-01", lecturer, "2026/2027", "Semester I", 30, "Room 501"));

        Assignment assignment = new Assignment(
                section,
                "Raft Consensus Protocol Project",
                "Implement Raft leader election and log replication",
                "Strict adherence to paper specification",
                AssignmentType.PROJECT,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(14),
                LocalDateTime.now().plusDays(16),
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

        AssignmentAttachment attachment = new AssignmentAttachment(
                saved,
                "raft_spec_key.pdf",
                "raft_specification.pdf",
                "stored_raft_spec.pdf",
                "application/pdf",
                1048576L,
                "checksum12345",
                lecturer
        );
        AssignmentAttachment savedAtt = attachmentRepository.save(attachment);
        assertThat(savedAtt.getId()).isNotNull();

        Assignment retrieved = assignmentRepository.findByIdWithDetails(saved.getId()).orElse(null);
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getTitle()).isEqualTo("Raft Consensus Protocol Project");
        assertThat(retrieved.getAssignmentType()).isEqualTo(AssignmentType.PROJECT);
    }
}

