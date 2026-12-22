package com.sums.university.service;

import com.sums.university.dto.assignments.AssignmentFilterDTO;
import com.sums.university.dto.assignments.AssignmentForm;
import com.sums.university.dto.assignments.AssignmentSummaryDTO;
import com.sums.university.dto.assignments.StudentHomeworkDTO;
import com.sums.university.entity.*;
import com.sums.university.exception.AssignmentAccessDeniedException;
import com.sums.university.exception.AssignmentValidationException;
import com.sums.university.repository.*;
import com.sums.university.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AssignmentStep7ComprehensiveTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final Instant FIXED_INSTANT = Instant.parse("2026-11-01T03:00:00Z"); // 10:00 AM in Phnom Penh

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private AssignmentSubmissionRepository submissionRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    @Mock
    private AssignmentAttachmentRepository attachmentRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private StorageService storageService;

    @Mock
    private AssessmentRepository assessmentRepository;

    private Clock fixedClock;
    private AssignmentDeadlineService deadlineService;
    private AssignmentNotificationService assignmentNotificationService;
    private AssignmentPublicationService publicationService;
    private AssignmentAttachmentService attachmentService;
    private AssignmentService assignmentService;

    private User lecturer1;
    private User lecturer2;
    private User adminUser;
    private User studentUser;
    private Course courseCS101;
    private ClassSection section1;
    private ClassSection section2;
    private Student student1;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(FIXED_INSTANT, ZONE);
        deadlineService = new AssignmentDeadlineService(fixedClock, 48L);

        assignmentNotificationService = new AssignmentNotificationService(enrollmentRepository, userRepository, notificationService);
        publicationService = new AssignmentPublicationService(assignmentRepository, deadlineService, assignmentNotificationService, auditLogRepository);
        attachmentService = new AssignmentAttachmentService(attachmentRepository, assignmentRepository, enrollmentRepository, storageService);
        assignmentService = new AssignmentService(assignmentRepository, submissionRepository, classSectionRepository,
                auditLogRepository, deadlineService, publicationService, attachmentService, assessmentRepository);

        Role lecturerRole = new Role("ROLE_LECTURER", "Lecturer");
        Role adminRole = new Role("ROLE_ADMIN", "Admin");
        Role studentRole = new Role("ROLE_STUDENT", "Student");

        lecturer1 = new User("dr_smith", "smith@agu.edu.kh", "hash", lecturerRole, "Dr. Robert Smith");
        lecturer1.setId(10L);

        lecturer2 = new User("prof_jones", "jones@agu.edu.kh", "hash", lecturerRole, "Prof. Alice Jones");
        lecturer2.setId(20L);

        adminUser = new User("admin", "admin@agu.edu.kh", "hash", adminRole, "Campus Administrator");
        adminUser.setId(1L);

        student1 = new Student("AGU2026001", "Meng", "Hong", "menghong@agu.edu.kh", "012345678");
        student1.setId(100L);

        studentUser = new User("menghong", "menghong@agu.edu.kh", "hash", studentRole, "Meng Hong");
        studentUser.setId(50L);
        studentUser.setStudent(student1);

        courseCS101 = new Course("CS101", "Data Structures & Algorithms", 4, "Computer Science", "Core course");
        courseCS101.setId(5L);

        section1 = new ClassSection(courseCS101, "SEC-01", lecturer1, "2026/2027", "Semester I", 40, "Room 301");
        section1.setId(500L);

        section2 = new ClassSection(courseCS101, "SEC-02", lecturer2, "2026/2027", "Semester I", 40, "Room 302");
        section2.setId(600L);
    }

    @Test
    @DisplayName("Scenario 1: Create valid assignment successfully")
    void test1_createValidAssignment() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L);
        form.setTitle("Binary Search Tree Implementation");
        form.setDescription("Implement BST operations in Java");
        form.setAssignmentType(AssignmentType.LAB_WORK);
        form.setDueAt(deadlineService.now().plusDays(7));
        form.setMaxScore(new BigDecimal("100.00"));
        form.setStatus(AssignmentStatus.DRAFT);

        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(invocation -> {
            Assignment a = invocation.getArgument(0);
            a.setId(1001L);
            return a;
        });

        Assignment created = assignmentService.createAssignment(form, lecturer1);

        assertNotNull(created);
        assertEquals(1001L, created.getId());
        assertEquals("Binary Search Tree Implementation", created.getTitle());
        assertEquals(AssignmentStatus.DRAFT, created.getStatus());
        verify(assignmentRepository).save(any(Assignment.class));
    }

    @Test
    @DisplayName("Scenario 2: Reject blank title")
    void test2_rejectBlankTitle() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L);
        form.setTitle("   ");
        form.setDueAt(deadlineService.now().plusDays(7));

        assertThrows(AssignmentValidationException.class, () -> assignmentService.createAssignment(form, lecturer1));
    }

    @Test
    @DisplayName("Scenario 3: Reject invalid class section")
    void test3_rejectInvalidClassSection() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(9999L);
        form.setTitle("Algorithm Analysis");
        form.setDueAt(deadlineService.now().plusDays(7));

        when(classSectionRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(AssignmentValidationException.class, () -> assignmentService.createAssignment(form, lecturer1));
    }

    @Test
    @DisplayName("Scenario 4: Reject unrelated lecturer")
    void test4_rejectUnrelatedLecturer() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L); // assigned to lecturer1
        form.setTitle("Sorting Algorithms Benchmark");
        form.setDueAt(deadlineService.now().plusDays(7));

        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));

        assertThrows(AssignmentAccessDeniedException.class, () -> assignmentService.createAssignment(form, lecturer2));
    }

    @Test
    @DisplayName("Scenario 5: Reject missing due date")
    void test5_rejectMissingDueDate() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L);
        form.setTitle("Graph Traversal");
        form.setDueAt(null);

        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));

        assertThrows(AssignmentValidationException.class, () -> assignmentService.createAssignment(form, lecturer1));
    }

    @Test
    @DisplayName("Scenario 6: Reject opening date after deadline")
    void test6_rejectOpeningDateAfterDeadline() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L);
        form.setTitle("Dynamic Programming Project");
        form.setOpeningAt(deadlineService.now().plusDays(10));
        form.setDueAt(deadlineService.now().plusDays(5)); // opening > due

        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));

        assertThrows(AssignmentValidationException.class, () -> assignmentService.createAssignment(form, lecturer1));
    }

    @Test
    @DisplayName("Scenario 7: Reject invalid closing date earlier than deadline")
    void test7_rejectClosingDateEarlierThanDeadline() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L);
        form.setTitle("Hash Tables Exploration");
        form.setDueAt(deadlineService.now().plusDays(7));
        form.setClosingAt(deadlineService.now().plusDays(3)); // closing < due

        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));

        assertThrows(AssignmentValidationException.class, () -> assignmentService.createAssignment(form, lecturer1));
    }

    @Test
    @DisplayName("Scenario 8: Save assignment as draft")
    void test8_saveAssignmentAsDraft() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(500L);
        form.setTitle("Draft Assignment");
        form.setDueAt(deadlineService.now().plusDays(5));
        form.setStatus(AssignmentStatus.DRAFT);

        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        Assignment a = assignmentService.createAssignment(form, lecturer1);
        assertEquals(AssignmentStatus.DRAFT, a.getStatus());
        assertNull(a.getPublishedAt());
    }

    @Test
    @DisplayName("Scenario 9: Publish valid assignment")
    void test9_publishValidAssignment() {
        Assignment draft = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(5),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        draft.setId(10L);

        when(assignmentRepository.findById(10L)).thenReturn(Optional.of(draft));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        Assignment published = publicationService.publishAssignment(10L, lecturer1);

        assertEquals(AssignmentStatus.PUBLISHED, published.getStatus());
        assertNotNull(published.getPublishedAt());
        assertEquals(lecturer1, published.getPublishedBy());
        verify(assignmentRepository).save(draft);
    }

    @Test
    @DisplayName("Scenario 10: Reject invalid publication transition from cancelled")
    void test10_rejectInvalidPublicationTransition() {
        Assignment cancelled = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(5),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.CANCELLED, lecturer1);
        cancelled.setId(10L);

        when(assignmentRepository.findById(10L)).thenReturn(Optional.of(cancelled));

        assertThrows(AssignmentValidationException.class, () -> publicationService.publishAssignment(10L, lecturer1));
    }

    @Test
    @DisplayName("Scenario 11: Schedule publication in future")
    void test11_schedulePublication() {
        Assignment draft = new Assignment(section1, "Lab 2", "Desc", deadlineService.now().plusDays(10),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        draft.setId(12L);

        when(assignmentRepository.findById(12L)).thenReturn(Optional.of(draft));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime futureDate = deadlineService.now().plusDays(2);
        Assignment scheduled = publicationService.scheduleAssignment(12L, futureDate, lecturer1);

        assertEquals(AssignmentStatus.SCHEDULED, scheduled.getStatus());
        assertEquals(futureDate, scheduled.getOpeningAt());
    }

    @Test
    @DisplayName("Scenario 12: Prevent unauthorized editing by another lecturer")
    void test12_preventUnauthorizedEditing() {
        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(5),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        assignment.setId(15L);

        when(assignmentRepository.findByIdWithDetails(15L)).thenReturn(Optional.of(assignment));

        AssignmentForm form = new AssignmentForm();
        form.setTitle("Hijacked Title");
        form.setClassSectionId(500L);
        form.setDueAt(deadlineService.now().plusDays(5));

        assertThrows(AssignmentAccessDeniedException.class, () -> assignmentService.updateAssignment(15L, form, lecturer2));
    }

    @Test
    @DisplayName("Scenario 13: Close assignment")
    void test13_closeAssignment() {
        Assignment published = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(5),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        published.setId(20L);

        when(assignmentRepository.findById(20L)).thenReturn(Optional.of(published));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        Assignment closed = publicationService.closeAssignment(20L, lecturer1);
        assertEquals(AssignmentStatus.CLOSED, closed.getStatus());
        assertNotNull(closed.getClosingAt());
    }

    @Test
    @DisplayName("Scenario 14: Archive assignment")
    void test14_archiveAssignment() {
        Assignment closed = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().minusDays(1),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.CLOSED, lecturer1);
        closed.setId(25L);

        when(assignmentRepository.findById(25L)).thenReturn(Optional.of(closed));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        Assignment archived = publicationService.archiveAssignment(25L, lecturer1);
        assertEquals(AssignmentStatus.ARCHIVED, archived.getStatus());
    }

    @Test
    @DisplayName("Scenario 15: Cancel assignment")
    void test15_cancelAssignment() {
        Assignment published = new Assignment(section1, "Midterm Project", "Desc", deadlineService.now().plusDays(5),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        published.setId(30L);

        when(assignmentRepository.findById(30L)).thenReturn(Optional.of(published));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        Assignment cancelled = publicationService.cancelAssignment(30L, lecturer1);
        assertEquals(AssignmentStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    @DisplayName("Scenario 16: Validate homework deadline state (NOT_OPEN, OPEN, OVERDUE, CLOSED)")
    void test16_validateHomeworkDeadlineStates() {
        LocalDateTime now = deadlineService.now();

        // NOT_OPEN
        Assignment notYetOpen = new Assignment();
        notYetOpen.setStatus(AssignmentStatus.PUBLISHED);
        notYetOpen.setOpeningAt(now.plusDays(2));
        notYetOpen.setDueAt(now.plusDays(5));
        assertEquals(AssignmentDeadlineState.NOT_OPEN, deadlineService.calculateDeadlineState(notYetOpen));

        // OPEN
        Assignment open = new Assignment();
        open.setStatus(AssignmentStatus.PUBLISHED);
        open.setOpeningAt(now.minusDays(1));
        open.setDueAt(now.plusDays(5)); // > 48h away
        assertEquals(AssignmentDeadlineState.OPEN, deadlineService.calculateDeadlineState(open));

        // OVERDUE (past due, late allowed, before closing)
        Assignment overdue = new Assignment();
        overdue.setStatus(AssignmentStatus.PUBLISHED);
        overdue.setDueAt(now.minusHours(5));
        overdue.setAllowLateSubmission(true);
        overdue.setClosingAt(now.plusDays(2));
        assertEquals(AssignmentDeadlineState.OVERDUE, deadlineService.calculateDeadlineState(overdue));

        // CLOSED
        Assignment closed = new Assignment();
        closed.setStatus(AssignmentStatus.CLOSED);
        assertEquals(AssignmentDeadlineState.CLOSED, deadlineService.calculateDeadlineState(closed));
    }

    @Test
    @DisplayName("Scenario 17: Calculate DUE_SOON state when within 48h threshold")
    void test17_calculateDueSoonStatus() {
        LocalDateTime now = deadlineService.now();

        Assignment dueSoon = new Assignment();
        dueSoon.setStatus(AssignmentStatus.PUBLISHED);
        dueSoon.setOpeningAt(now.minusDays(2));
        dueSoon.setDueAt(now.plusHours(24)); // 24h away <= 48h

        assertEquals(AssignmentDeadlineState.DUE_SOON, deadlineService.calculateDeadlineState(dueSoon));
    }

    @Test
    @DisplayName("Scenario 18: Filter assignments by course")
    void test18_filterAssignmentsByCourse() {
        Assignment a1 = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        a1.setId(1L);

        when(assignmentRepository.filterAssignments(null, null, null, 5L, null, null))
                .thenReturn(List.of(a1));

        AssignmentFilterDTO filter = new AssignmentFilterDTO();
        filter.setCourseId(5L);

        List<AssignmentSummaryDTO> results = assignmentService.getFilteredAssignments(filter);
        assertEquals(1, results.size());
        assertEquals(1L, results.get(0).getId());
    }

    @Test
    @DisplayName("Scenario 19: Filter assignments by status")
    void test19_filterAssignmentsByStatus() {
        Assignment a1 = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        a1.setId(1L);

        when(assignmentRepository.filterAssignments(AssignmentStatus.DRAFT, null, null, null, null, null))
                .thenReturn(List.of(a1));

        AssignmentFilterDTO filter = new AssignmentFilterDTO();
        filter.setStatus(AssignmentStatus.DRAFT);

        List<AssignmentSummaryDTO> results = assignmentService.getFilteredAssignments(filter);
        assertEquals(1, results.size());
        assertEquals(AssignmentStatus.DRAFT, results.get(0).getStatus());
    }

    @Test
    @DisplayName("Scenario 20: Filter assignments by semester")
    void test20_filterAssignmentsBySection() {
        Assignment a1 = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        a1.setId(1L);

        when(assignmentRepository.filterAssignments(null, null, 500L, null, null, null))
                .thenReturn(List.of(a1));

        AssignmentFilterDTO filter = new AssignmentFilterDTO();
        filter.setSectionId(500L);

        List<AssignmentSummaryDTO> results = assignmentService.getFilteredAssignments(filter);
        assertEquals(1, results.size());
        assertEquals("CS101", results.get(0).getCourseCode());
    }

    @Test
    @DisplayName("Scenario 21: Reject empty attachment upload")
    void test21_rejectEmptyAttachmentUpload() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "test.pdf", "application/pdf", new byte[0]);

        assertThrows(AssignmentValidationException.class, () ->
                attachmentService.uploadAttachment(1L, emptyFile, lecturer1));
    }

    @Test
    @DisplayName("Scenario 22: Reject oversized attachment exceeding 15MB")
    void test22_rejectOversizedAttachment() {
        byte[] oversizedBytes = new byte[16 * 1024 * 1024]; // 16MB
        MockMultipartFile largeFile = new MockMultipartFile("file", "big.pdf", "application/pdf", oversizedBytes);

        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        assignment.setId(1L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(attachmentRepository.countActiveByAssignmentId(1L)).thenReturn(0L);

        assertThrows(AssignmentValidationException.class, () ->
                attachmentService.uploadAttachment(1L, largeFile, lecturer1));
    }

    @Test
    @DisplayName("Scenario 23: Reject disallowed file type (e.g., .exe, .sh)")
    void test23_rejectDisallowedFileType() {
        MockMultipartFile exeFile = new MockMultipartFile("file", "malware.exe", "application/octet-stream", "MZ...".getBytes());

        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        assignment.setId(1L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(attachmentRepository.countActiveByAssignmentId(1L)).thenReturn(0L);

        assertThrows(AssignmentValidationException.class, () ->
                attachmentService.uploadAttachment(1L, exeFile, lecturer1));
    }

    @Test
    @DisplayName("Scenario 24: Reject unsafe filename with path traversal")
    void test24_rejectUnsafeFilename() {
        MockMultipartFile traversalFile = new MockMultipartFile("file", "../../etc/passwd.pdf", "application/pdf", "data".getBytes());

        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        assignment.setId(1L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(attachmentRepository.countActiveByAssignmentId(1L)).thenReturn(0L);

        assertThrows(AssignmentValidationException.class, () ->
                attachmentService.uploadAttachment(1L, traversalFile, lecturer1));
    }

    @Test
    @DisplayName("Scenario 25: Reject path traversal attempt with null bytes")
    void test25_rejectPathTraversalNullBytes() {
        MockMultipartFile nullByteFile = new MockMultipartFile("file", "file\0.pdf", "application/pdf", "data".getBytes());

        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        assignment.setId(1L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(attachmentRepository.countActiveByAssignmentId(1L)).thenReturn(0L);

        assertThrows(AssignmentValidationException.class, () ->
                attachmentService.uploadAttachment(1L, nullByteFile, lecturer1));
    }

    @Test
    @DisplayName("Scenario 26: Prevent unauthorized download by non-enrolled student")
    void test26_preventUnauthorizedDownload() {
        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        assignment.setId(1L);

        AssignmentAttachment att = new AssignmentAttachment(assignment, "storage123", "lab1.pdf", "storage123.pdf", "application/pdf", 1000L, "hash", lecturer1);
        att.setId(50L);

        when(attachmentRepository.findById(50L)).thenReturn(Optional.of(att));
        // student is NOT enrolled:
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(100L, 500L)).thenReturn(false);

        assertThrows(AssignmentAccessDeniedException.class, () ->
                attachmentService.loadAttachmentResource(1L, 50L, studentUser, 100L));
    }

    @Test
    @DisplayName("Scenario 27: Ensure no duplicate notifications are sent to students enrolled multiple times")
    void test27_ensureNoDuplicateNotifications() {
        Enrollment e1 = new Enrollment(student1, section1, EnrollmentStatus.ENROLLED);
        Enrollment e2 = new Enrollment(student1, section1, EnrollmentStatus.ENROLLED); // duplicate record

        when(enrollmentRepository.findByClassSectionIdAndStatus(500L, EnrollmentStatus.ENROLLED))
                .thenReturn(List.of(e1, e2));
        when(userRepository.findByStudentId(100L)).thenReturn(Optional.of(studentUser));

        Assignment assignment = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(2),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        assignment.setId(1L);

        assignmentNotificationService.notifyAssignmentPublished(assignment);

        // Should only be called once because Set deduplication ensures idempotency
        verify(notificationService, times(1)).createNotification(eq(studentUser.getId()), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Scenario 28: Preserve correct student visibility of published assignments only")
    void test28_preserveCorrectStudentVisibility() {
        Assignment pub = new Assignment(section1, "Pub Lab", "Desc", deadlineService.now().plusDays(3),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.PUBLISHED, lecturer1);
        pub.setId(10L);

        when(assignmentRepository.findPublishedAssignmentsForStudent(100L)).thenReturn(List.of(pub));
        when(submissionRepository.findStudentSubmissionsWithDetails(100L)).thenReturn(Collections.emptyList());

        List<StudentHomeworkDTO> list = assignmentService.getStudentHomeworkList(100L, "ALL");

        assertEquals(1, list.size());
        assertEquals("Pub Lab", list.get(0).getTitle());
        assertFalse(list.get(0).isSubmitted());
    }

    @Test
    @DisplayName("Scenario 29: Prevent unpublished assignment leakage to students")
    void test29_preventUnpublishedAssignmentLeakage() {
        // Query to repository returns ONLY published assignments for enrolled sections
        when(assignmentRepository.findPublishedAssignmentsForStudent(100L)).thenReturn(Collections.emptyList());

        List<StudentHomeworkDTO> list = assignmentService.getStudentHomeworkList(100L, "ALL");
        assertTrue(list.isEmpty());
    }

    @Test
    @DisplayName("Scenario 30: Handle concurrent assignment updates using version lock")
    void test30_handleConcurrentUpdates() {
        Assignment a = new Assignment(section1, "Lab 1", "Desc", deadlineService.now().plusDays(3),
                new BigDecimal("100.00"), SubmissionType.BOTH, AssignmentStatus.DRAFT, lecturer1);
        a.setId(10L);
        a.setVersion(1L);

        when(assignmentRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(a));
        when(classSectionRepository.findById(500L)).thenReturn(Optional.of(section1));
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

        AssignmentForm form = new AssignmentForm(a);
        form.setTitle("Updated Lab 1");

        Assignment updated = assignmentService.updateAssignment(10L, form, lecturer1);
        assertEquals("Updated Lab 1", updated.getTitle());
        assertEquals(1L, updated.getVersion());
    }
}

