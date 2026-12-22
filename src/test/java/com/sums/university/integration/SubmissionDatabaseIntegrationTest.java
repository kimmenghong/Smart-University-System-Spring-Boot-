package com.sums.university.integration;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.service.SubmissionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SubmissionDatabaseIntegrationTest {

    @Autowired
    private AssignmentSubmissionRepository submissionRepository;

    @Autowired
    private AssignmentSubmissionAttemptRepository attemptRepository;

    @Autowired
    private SubmissionAttachmentRepository attachmentRepository;

    @Autowired
    private SubmissionFeedbackRepository feedbackRepository;

    @Autowired
    private AssignmentExtensionRepository extensionRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassSectionRepository classSectionRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private com.sums.university.service.SubmissionReviewService submissionReviewService;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    @Test
    @DisplayName("1. Persists submission with attempt, attachment, and feedback records")
    void testPersistSubmissionCascade() {
        Course course = courseRepository.save(new Course("IT301", "Database Systems", 3, "IT", "Desc"));
        ClassSection section = new ClassSection();
        section.setCourse(course);
        section.setSectionCode("SEC-IT301");
        section = classSectionRepository.save(section);

        Student student = studentRepository.save(new Student("STU-DB-01", "Dara", "Sok", "dara@agu.edu.kh", "099112233"));

        Assignment assignment = new Assignment();
        assignment.setTitle("SQL Optimization Assignment");
        assignment.setClassSection(section);
        assignment.setStatus(AssignmentStatus.PUBLISHED);
        assignment.setSubmissionType(SubmissionType.ONLINE_TEXT);
        assignment.setMaxScore(BigDecimal.valueOf(100));
        assignment.setDueAt(LocalDateTime.now().plusDays(7));
        assignment = assignmentRepository.save(assignment);

        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setAssignment(assignment);
        sub.setStudent(student);
        sub.setSubmissionText("EXPLAIN ANALYZE SELECT * FROM students;");
        sub.setStatus(SubmissionStatus.SUBMITTED);
        sub.setCurrentAttemptNumber(1);
        sub = submissionRepository.save(sub);

        AssignmentSubmissionAttempt attempt = new AssignmentSubmissionAttempt(
                sub, 1, sub.getSubmissionText(), LocalDateTime.now(),
                assignment.getDueAt(), false, SubmissionAttemptStatus.SUBMITTED
        );
        attempt = attemptRepository.save(attempt);

        SubmissionAttachment att = new SubmissionAttachment(
                attempt, "storage-key-1", "query_plan.txt", "stored_query_plan.txt",
                "text/plain", 1024L, "dummyhash", "STU-DB-01"
        );
        attachmentRepository.save(att);

        SubmissionFeedback fb = new SubmissionFeedback(
                attempt, 1L, "Dr. Sarah", "Good index utilization.",
                "Query structure", null, null, "Private note", true
        );
        feedbackRepository.save(fb);

        assertThat(sub.getId()).isNotNull();
        assertThat(attempt.getId()).isNotNull();
        assertThat(att.getId()).isNotNull();
        assertThat(fb.getId()).isNotNull();

        Optional<AssignmentSubmission> fetched = submissionRepository.findById(sub.getId());
        assertThat(fetched).isPresent();
        assertThat(fetched.get().getStatus()).isEqualTo(SubmissionStatus.SUBMITTED);

        entityManager.flush();
        entityManager.clear();
        var form = new com.sums.university.dto.submissions.SubmissionFeedbackForm();
        form.setGeneralFeedback("The revised query uses the correct index.");
        form.setStudentVisible(true);
        var saved = submissionReviewService.saveFeedback(sub.getId(), attempt.getId(), form, 1L, "Dr. Sarah");
        assertThat(saved.getId()).isNotNull();
        entityManager.flush();
        entityManager.clear();
        var reloaded = attemptRepository.findByIdWithDetails(attempt.getId()).orElseThrow();
        assertThat(reloaded.getAttachments()).hasSize(1);
        assertThat(reloaded.getFeedbackList()).hasSize(2);
        assertThat(submissionRepository.findById(sub.getId()).orElseThrow().getFeedback())
                .isEqualTo("The revised query uses the correct index.");
    }

    @Test
    @DisplayName("2. Persists and resolves deadline extension in database")
    void testPersistAssignmentExtension() {
        Course course = courseRepository.save(new Course("IT302", "Web Systems", 3, "IT", "Desc"));
        ClassSection section = new ClassSection();
        section.setCourse(course);
        section.setSectionCode("SEC-IT302");
        section = classSectionRepository.save(section);

        Student student = studentRepository.save(new Student("STU-DB-02", "Bopha", "Keo", "bopha@agu.edu.kh", "099112244"));

        Assignment assignment = new Assignment();
        assignment.setTitle("API Integration Homework");
        assignment.setClassSection(section);
        assignment.setStatus(AssignmentStatus.PUBLISHED);
        assignment.setDueAt(LocalDateTime.now().plusDays(2));
        assignment = assignmentRepository.save(assignment);

        LocalDateTime extendedDate = LocalDateTime.now().plusDays(5);
        AssignmentExtension ext = new AssignmentExtension(
                assignment, student, extendedDate, null, "admin", "Institutional project extension"
        );
        ext = extensionRepository.save(ext);

        assertThat(ext.getId()).isNotNull();
        Optional<AssignmentExtension> found = extensionRepository.findByAssignmentIdAndStudentId(assignment.getId(), student.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getExtendedDueAt()).isEqualTo(extendedDate);
        assertThat(found.get().getApprovedBy()).isEqualTo("admin");
    }
}

