package com.sums.university.service;

import com.sums.university.dto.submissions.*;
import com.sums.university.entity.*;
import com.sums.university.exception.SubmissionDeadlineException;
import com.sums.university.exception.SubmissionValidationException;
import com.sums.university.repository.*;
import com.sums.university.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SubmissionStep8ComprehensiveTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final Instant FIXED_INSTANT = Instant.parse("2026-11-05T03:00:00Z"); // 10:00 AM in Phnom Penh

    @Mock
    private AssignmentSubmissionRepository submissionRepository;

    @Mock
    private AssignmentSubmissionAttemptRepository attemptRepository;

    @Mock
    private SubmissionAttachmentRepository attachmentRepository;

    @Mock
    private SubmissionFeedbackRepository feedbackRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AssignmentExtensionRepository extensionRepository;

    @Mock
    private GradePublicationRepository publicationRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GradeService gradeService;

    private Clock clock;
    private SubmissionDeadlineService deadlineService;
    private SubmissionFileService fileService;
    private SubmissionAttemptService attemptService;
    private SubmissionNotificationService notificationHelper;
    private SubmissionReviewService reviewService;
    private SubmissionGradingService gradingService;
    private SubmissionService submissionService;

    private Student student;
    private ClassSection classSection;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(FIXED_INSTANT, ZONE);
        deadlineService = new SubmissionDeadlineService(clock, extensionRepository);
        fileService = new SubmissionFileService(storageService);
        attemptService = new SubmissionAttemptService(attemptRepository, attachmentRepository);
        notificationHelper = new SubmissionNotificationService(notificationService, userRepository);
        reviewService = new SubmissionReviewService(submissionRepository, attemptRepository, feedbackRepository, publicationRepository, notificationHelper);
        gradingService = new SubmissionGradingService(submissionRepository, attemptRepository, feedbackRepository, gradeService, notificationHelper, auditLogRepository);

        submissionService = new SubmissionService(
                submissionRepository,
                assignmentRepository,
                enrollmentRepository,
                studentRepository,
                null,
                auditLogRepository
        );
        submissionService.setExtendedDependencies(
                deadlineService,
                fileService,
                attemptService,
                notificationHelper,
                gradingService,
                reviewService,
                publicationRepository,
                extensionRepository
        );

        student = new Student("STU-101", "Sokha", "Sen", "sokha@agu.edu.kh", "012345678");
        student.setId(10L);

        User lecturerUser = new User();
        lecturerUser.setId(5L);
        lecturerUser.setUsername("dr.sarah");

        Course course = new Course("CS201", "Java Programming II", 3, "Computer Science", "Advanced Object-Oriented Design");
        course.setId(1L);

        classSection = new ClassSection();
        classSection.setId(100L);
        classSection.setSectionCode("SEC-CS201");
        classSection.setCourse(course);
        classSection.setLecturer(lecturerUser);

        assignment = new Assignment();
        assignment.setId(1L);
        assignment.setTitle("Project 1: Polymorphism");
        assignment.setClassSection(classSection);
        assignment.setStatus(AssignmentStatus.PUBLISHED);
        assignment.setSubmissionType(SubmissionType.ONLINE_TEXT);
        assignment.setMaxScore(BigDecimal.valueOf(100));
        assignment.setOpeningAt(LocalDateTime.of(2026, 11, 1, 8, 0));
        assignment.setDueAt(LocalDateTime.of(2026, 11, 10, 23, 59));
        assignment.setClosingAt(LocalDateTime.of(2026, 11, 15, 23, 59));
        assignment.setAllowLateSubmission(true);
    }

    @Test
    @DisplayName("1. Successfully submits valid online text homework")
    void testValidTextSubmission() {
        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.empty());
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> {
            AssignmentSubmission s = i.getArgument(0);
            s.setId(1001L);
            return s;
        });
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> {
            AssignmentSubmissionAttempt a = i.getArgument(0);
            a.setId(5001L);
            return a;
        });

        AssignmentSubmission result = submissionService.submitWork(10L, 1L, "Here is my polymorphous OOP code.", null, false, true);

        assertNotNull(result);
        assertEquals(SubmissionStatus.SUBMITTED, result.getStatus());
        assertEquals("Here is my polymorphous OOP code.", result.getSubmissionText());
        assertFalse(result.isLate());
        verify(submissionRepository, atLeastOnce()).save(any(AssignmentSubmission.class));
    }

    @Test
    @DisplayName("2. Successfully submits valid file upload homework")
    void testValidFileSubmission() {
        assignment.setSubmissionType(SubmissionType.FILE_UPLOAD);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.empty());
        when(storageService.storeStream(any(InputStream.class), eq("homework.pdf"), eq("submissions"))).thenReturn("uuid-stored.pdf");
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> {
            AssignmentSubmission s = i.getArgument(0);
            s.setId(1002L);
            return s;
        });
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> {
            AssignmentSubmissionAttempt a = i.getArgument(0);
            a.setId(5002L);
            return a;
        });
        when(attachmentRepository.save(any(SubmissionAttachment.class))).thenAnswer(i -> {
            SubmissionAttachment att = i.getArgument(0);
            att.setId(9001L);
            return att;
        });

        MockMultipartFile file = new MockMultipartFile("files", "homework.pdf", "application/pdf", "%PDF-1.7\nTest document".getBytes());
        AssignmentSubmission result = submissionService.submitWork(10L, 1L, null, List.of(file), false, true);

        assertNotNull(result);
        assertEquals(SubmissionStatus.SUBMITTED, result.getStatus());
        assertEquals("uuid-stored.pdf", result.getFilePath());
    }

    @Test
    @DisplayName("3. Successfully submits both text and file when type is BOTH")
    void testValidTextAndFileSubmission() {
        assignment.setSubmissionType(SubmissionType.BOTH);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.empty());
        when(storageService.storeStream(any(InputStream.class), eq("solution.zip"), eq("submissions"))).thenReturn("uuid-solution.zip");
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> {
            AssignmentSubmission s = i.getArgument(0);
            s.setId(1003L);
            return s;
        });
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> {
            AssignmentSubmissionAttempt a = i.getArgument(0);
            a.setId(5003L);
            return a;
        });
        when(attachmentRepository.save(any(SubmissionAttachment.class))).thenAnswer(i -> {
            SubmissionAttachment att = i.getArgument(0);
            att.setId(9002L);
            return att;
        });

        MockMultipartFile file = new MockMultipartFile("files", "solution.zip", "application/zip", new byte[]{80, 75, 5, 6, 0, 0, 0, 0});
        AssignmentSubmission result = submissionService.submitWork(10L, 1L, "Source code explanation", List.of(file), false, true);

        assertNotNull(result);
        assertEquals(SubmissionStatus.SUBMITTED, result.getStatus());
    }

    @Test
    @DisplayName("4. Rejects submission when required text is missing for ONLINE_TEXT")
    void testRejectMissingRequiredText() {
        assignment.setSubmissionType(SubmissionType.ONLINE_TEXT);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        assertThrows(SubmissionValidationException.class, () ->
                submissionService.submitWork(10L, 1L, "   ", null, false, true));
    }

    @Test
    @DisplayName("5. Rejects submission when required file is missing for FILE_UPLOAD")
    void testRejectMissingRequiredFile() {
        assignment.setSubmissionType(SubmissionType.FILE_UPLOAD);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        assertThrows(SubmissionValidationException.class, () ->
                submissionService.submitWork(10L, 1L, "Some text", Collections.emptyList(), false, true));
    }

    @Test
    @DisplayName("6. Rejects submission when student is not enrolled in the class section")
    void testRejectUnenrolledStudent() {
        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(false);

        assertThrows(AccessDeniedException.class, () ->
                submissionService.submitWork(10L, 1L, "Text", null, false, true));
    }

    @Test
    @DisplayName("7. Rejects submission when assignment is not in PUBLISHED status")
    void testRejectUnpublishedAssignment() {
        assignment.setStatus(AssignmentStatus.DRAFT);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        assertThrows(SubmissionDeadlineException.class, () ->
                submissionService.submitWork(10L, 1L, "Text", null, false, true));
    }

    @Test
    @DisplayName("8. Rejects submission before assignment opening date")
    void testRejectSubmissionBeforeOpeningTime() {
        assignment.setOpeningAt(LocalDateTime.of(2026, 11, 6, 8, 0)); // opens tomorrow

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        assertThrows(SubmissionDeadlineException.class, () ->
                submissionService.submitWork(10L, 1L, "Text", null, false, true));
    }

    @Test
    @DisplayName("9. Rejects submission after hard closing deadline")
    void testRejectSubmissionAfterClosingTime() {
        assignment.setClosingAt(LocalDateTime.of(2026, 11, 4, 23, 59)); // closed yesterday

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        assertThrows(SubmissionDeadlineException.class, () ->
                submissionService.submitWork(10L, 1L, "Text", null, false, true));
    }

    @Test
    @DisplayName("10. Marks submission as LATE when submitted past due date but before closing")
    void testLateSubmissionRecorded() {
        assignment.setDueAt(LocalDateTime.of(2026, 11, 4, 23, 59)); // due yesterday
        assignment.setClosingAt(LocalDateTime.of(2026, 11, 10, 23, 59)); // closes in 5 days
        assignment.setAllowLateSubmission(true);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.empty());
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> i.getArgument(0));
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> i.getArgument(0));

        AssignmentSubmission result = submissionService.submitWork(10L, 1L, "Late homework text", null, false, true);

        assertNotNull(result);
        assertTrue(result.isLate());
        assertEquals(SubmissionStatus.LATE_SUBMITTED, result.getStatus());
    }

    @Test
    @DisplayName("11. Rejects late submission if assignment policy prohibits late submissions")
    void testRejectLateWhenNotAllowed() {
        assignment.setDueAt(LocalDateTime.of(2026, 11, 4, 23, 59)); // due yesterday
        assignment.setClosingAt(null);
        assignment.setAllowLateSubmission(false);

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        assertThrows(SubmissionDeadlineException.class, () ->
                submissionService.submitWork(10L, 1L, "Late text", null, false, true));
    }

    @Test
    @DisplayName("12. Individual extension extends due date for specific student")
    void testIndividualExtensionApplied() {
        assignment.setDueAt(LocalDateTime.of(2026, 11, 4, 23, 59)); // standard due yesterday
        AssignmentExtension ext = new AssignmentExtension(
                assignment, student,
                LocalDateTime.of(2026, 11, 8, 23, 59), // extended due date
                null, "dr.sarah", "Medical extension"
        );
        when(extensionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.of(ext));

        LocalDateTime effectiveDue = deadlineService.resolveEffectiveDueAt(assignment, 10L);
        assertEquals(LocalDateTime.of(2026, 11, 8, 23, 59), effectiveDue);

        // Now (Nov 5) is before extended due date (Nov 8), so not late!
        boolean isLate = deadlineService.validateSubmissionWindow(assignment, 10L);
        assertFalse(isLate);
    }

    @Test
    @DisplayName("13. Saves draft without marking as formally submitted")
    void testSaveDraft() {
        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.empty());
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> {
            AssignmentSubmission s = i.getArgument(0);
            s.setId(2001L);
            return s;
        });
        when(attemptRepository.findTopBySubmissionIdOrderByAttemptNumberDesc(2001L)).thenReturn(Optional.empty());
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> i.getArgument(0));

        AssignmentSubmission draft = submissionService.saveDraft(10L, 1L, "Draft in progress...", null);

        assertNotNull(draft);
        assertEquals(SubmissionStatus.DRAFT, draft.getStatus());
        assertEquals("Draft in progress...", draft.getSubmissionText());
    }

    @Test
    @DisplayName("14. Resubmission increments attempt number to 2 while preserving attempt 1")
    void testResubmissionCreatesNewAttempt() {
        AssignmentSubmission existing = new AssignmentSubmission();
        existing.setId(3001L);
        existing.setAssignment(assignment);
        existing.setStudent(student);
        existing.setCurrentAttemptNumber(1);
        existing.setStatus(SubmissionStatus.RETURNED_FOR_REVISION);

        AssignmentSubmissionAttempt attempt1 = new AssignmentSubmissionAttempt(
                existing, 1, "Attempt 1 text", LocalDateTime.of(2026, 11, 2, 10, 0),
                assignment.getDueAt(), false, SubmissionAttemptStatus.SUBMITTED
        );

        when(assignmentRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(10L, 100L)).thenReturn(true);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L)).thenReturn(Optional.of(existing));
        when(attemptRepository.findTopBySubmissionIdOrderByAttemptNumberDesc(3001L)).thenReturn(Optional.of(attempt1));
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> i.getArgument(0));
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> i.getArgument(0));

        AssignmentSubmission result = submissionService.submitWork(10L, 1L, "Improved attempt 2 code", null, false, true);

        assertNotNull(result);
        assertEquals(2, result.getCurrentAttemptNumber());
        assertEquals(SubmissionStatus.SUBMITTED, result.getStatus());
        assertEquals("Improved attempt 2 code", result.getSubmissionText());
    }

    @Test
    @DisplayName("15. Rejects file upload exceeding 20MB limit")
    void testRejectOversizedFile() {
        byte[] largeBytes = new byte[21 * 1024 * 1024]; // 21 MB
        MockMultipartFile largeFile = new MockMultipartFile("file", "large.pdf", "application/pdf", largeBytes);

        assertThrows(SubmissionValidationException.class, () ->
                fileService.storeSubmissionFile(largeFile, "STU-101"));
    }

    @Test
    @DisplayName("16. Rejects unallowed file extension (.exe)")
    void testRejectInvalidExtension() {
        MockMultipartFile exeFile = new MockMultipartFile("file", "malicious.exe", "application/octet-stream", "dummy".getBytes());

        assertThrows(SubmissionValidationException.class, () ->
                fileService.storeSubmissionFile(exeFile, "STU-101"));
    }

    @Test
    @DisplayName("17. Rejects path traversal filename pattern")
    void testRejectPathTraversal() {
        MockMultipartFile traversalFile = new MockMultipartFile("file", "../../../etc/passwd", "text/plain", "dummy".getBytes());

        assertThrows(SubmissionValidationException.class, () ->
                fileService.storeSubmissionFile(traversalFile, "STU-101"));
    }

    @Test
    @DisplayName("18. Return for revision sets status to RETURNED_FOR_REVISION and saves instructions")
    void testReturnForRevision() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(4001L);
        sub.setAssignment(assignment);
        sub.setStudent(student);
        sub.setCurrentAttemptNumber(1);
        sub.setStatus(SubmissionStatus.SUBMITTED);

        AssignmentSubmissionAttempt att = new AssignmentSubmissionAttempt(
                sub, 1, "Work", LocalDateTime.now(), assignment.getDueAt(), false, SubmissionAttemptStatus.SUBMITTED
        );
        att.setId(8001L);

        when(submissionRepository.findByIdWithDetails(4001L)).thenReturn(Optional.of(sub));
        when(attemptRepository.findById(8001L)).thenReturn(Optional.of(att));
        when(attemptRepository.save(any(AssignmentSubmissionAttempt.class))).thenAnswer(i -> i.getArgument(0));
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> i.getArgument(0));

        SubmissionRevisionForm form = new SubmissionRevisionForm(4001L, 8001L);
        form.setReason("Incomplete test cases");
        form.setRevisionInstructions("Please add JUnit test cases and re-upload.");

        AssignmentSubmission returned = reviewService.returnForRevision(4001L, 8001L, form, 5L, "Dr. Sarah");

        assertNotNull(returned);
        assertEquals(SubmissionStatus.RETURNED_FOR_REVISION, returned.getStatus());
        assertNotNull(returned.getReturnedAt());
        verify(feedbackRepository).save(any(SubmissionFeedback.class));
    }

    @Test
    @DisplayName("19. Lecturer saves feedback with student visibility")
    void testSaveLecturerFeedback() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(4002L);
        sub.setAssignment(assignment);
        sub.setStudent(student);

        AssignmentSubmissionAttempt att = new AssignmentSubmissionAttempt(
                sub, 1, "Work", LocalDateTime.now(), assignment.getDueAt(), false, SubmissionAttemptStatus.SUBMITTED
        );
        att.setId(8002L);

        when(attemptRepository.findByIdWithDetails(8002L)).thenReturn(Optional.of(att));
        when(feedbackRepository.save(any(SubmissionFeedback.class))).thenAnswer(i -> i.getArgument(0));

        SubmissionFeedbackForm form = new SubmissionFeedbackForm(8002L);
        form.setGeneralFeedback("Good algorithmic efficiency.");
        form.setStrengths("Clean syntax.");
        form.setStudentVisible(true);

        SubmissionFeedback fb = reviewService.saveFeedback(8002L, form, 5L, "Dr. Sarah");

        assertNotNull(fb);
        assertEquals("Good algorithmic efficiency.", fb.getGeneralFeedback());
        assertTrue(fb.isStudentVisible());
    }

    @Test
    @DisplayName("20. Scoring rejects negative score")
    void testRejectNegativeScore() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(5001L);
        sub.setAssignment(assignment);
        when(submissionRepository.findByIdWithDetails(5001L)).thenReturn(Optional.of(sub));

        SubmissionGradeForm form = new SubmissionGradeForm(5001L, null);
        form.setScore(BigDecimal.valueOf(-5));

        assertThrows(SubmissionValidationException.class, () ->
                gradingService.gradeSubmission(form, 5L, "dr.sarah"));
    }

    @Test
    @DisplayName("21. Scoring rejects score exceeding maximum score")
    void testRejectScoreExceedingMax() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(5001L);
        sub.setAssignment(assignment); // maxScore = 100
        when(submissionRepository.findByIdWithDetails(5001L)).thenReturn(Optional.of(sub));

        SubmissionGradeForm form = new SubmissionGradeForm(5001L, null);
        form.setScore(BigDecimal.valueOf(105));

        assertThrows(SubmissionValidationException.class, () ->
                gradingService.gradeSubmission(form, 5L, "dr.sarah"));
    }

    @Test
    @DisplayName("22. Scoring successfully saves grade and updates status to GRADED")
    void testSuccessfulGrading() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(5002L);
        sub.setAssignment(assignment);
        sub.setStudent(student);

        AssignmentSubmissionAttempt att = new AssignmentSubmissionAttempt(
                sub, 1, "Work", LocalDateTime.now(), assignment.getDueAt(), false, SubmissionAttemptStatus.SUBMITTED
        );
        sub.addAttempt(att);

        when(submissionRepository.findByIdWithDetails(5002L)).thenReturn(Optional.of(sub));
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenAnswer(i -> i.getArgument(0));

        SubmissionGradeForm form = new SubmissionGradeForm(5002L, null);
        form.setScore(BigDecimal.valueOf(95.5));
        form.setGeneralFeedback("Excellent implementation.");
        form.setSyncWithAssessment(false);

        AssignmentSubmission graded = gradingService.gradeSubmission(form, 5L, "dr.sarah");

        assertNotNull(graded);
        assertEquals(SubmissionStatus.GRADED, graded.getStatus());
        assertEquals(BigDecimal.valueOf(95.5), graded.getGrade());
        assertEquals("dr.sarah", graded.getGradedBy());
        assertNotNull(graded.getGradedAt());
    }

    @Test
    @DisplayName("23. Grade privacy: student cannot view grade if not officially published")
    void testGradePrivacyUnpublished() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(6001L);
        sub.setAssignment(assignment);
        sub.setStudent(student);
        sub.setStatus(SubmissionStatus.GRADED);
        sub.setGrade(BigDecimal.valueOf(90));

        when(submissionRepository.findByIdWithDetails(6001L)).thenReturn(Optional.of(sub));
        when(publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(100L)).thenReturn(Optional.empty()); // No published publication

        SubmissionDetailsDTO details = submissionService.getSubmissionDetails(6001L, 10L, false);

        assertNotNull(details);
        assertFalse(details.isGradePublished());
        assertNull(details.getGrade(), "Grade must be hidden from student when not officially published");
    }

    @Test
    @DisplayName("24. Grade privacy: student sees grade once officially published")
    void testGradePrivacyPublished() {
        AssignmentSubmission sub = new AssignmentSubmission();
        sub.setId(6002L);
        sub.setAssignment(assignment);
        sub.setStudent(student);
        sub.setStatus(SubmissionStatus.GRADED);
        sub.setGrade(BigDecimal.valueOf(92.5));

        GradePublication publication = new GradePublication();
        publication.setStatus(PublicationStatus.PUBLISHED);

        when(submissionRepository.findByIdWithDetails(6002L)).thenReturn(Optional.of(sub));
        when(publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(100L)).thenReturn(Optional.of(publication));

        SubmissionDetailsDTO details = submissionService.getSubmissionDetails(6002L, 10L, false);

        assertNotNull(details);
        assertTrue(details.isGradePublished());
        assertEquals(BigDecimal.valueOf(92.5), details.getGrade());
    }
}
