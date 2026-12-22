package com.sums.university.service;

import com.sums.university.dto.assignments.AssignmentForm;
import com.sums.university.dto.assignments.SubmissionForm;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentAndSubmissionServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private AssignmentSubmissionRepository submissionRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AcademicAuditLogRepository auditLogRepository;

    private FileStorageService fileStorageService;
    private AssignmentService assignmentService;
    private SubmissionService submissionService;

    @TempDir
    Path tempUploadDir;

    private Course sampleCourse;
    private User sampleLecturer;
    private ClassSection sampleSection;
    private Student sampleStudent;
    private Assignment sampleAssignment;

    @BeforeEach
    void setUp() {
        fileStorageService = new FileStorageService(tempUploadDir);
        assignmentService = new AssignmentService(assignmentRepository, submissionRepository, classSectionRepository, auditLogRepository);
        submissionService = new SubmissionService(submissionRepository, assignmentRepository, enrollmentRepository,
                studentRepository, fileStorageService, auditLogRepository);

        sampleCourse = new Course("CS304", "Java Web Development", 4, "Computer Science", "Desc");
        sampleCourse.setId(10L);

        sampleLecturer = new User("lecturer", "lec@sums.edu.kh", "hash", new Role("ROLE_LECTURER", "Lecturer"), "Dr. Jenkins");
        sampleLecturer.setId(2L);

        sampleSection = new ClassSection(sampleCourse, "SEC-01", sampleLecturer, "2026/2027", "Semester II", 30, "Lab 205");
        sampleSection.setId(100L);

        sampleStudent = new Student("SUMS001", "Meng", "Hong", "menghong@example.com", "012345678");
        sampleStudent.setId(1L);

        sampleAssignment = new Assignment(sampleSection, "Lab 1", "Build Spring app",
                LocalDateTime.now().plusDays(3), new BigDecimal("100.00"),
                SubmissionType.BOTH, AssignmentStatus.PUBLISHED, sampleLecturer);
        sampleAssignment.setId(50L);
    }

    @Test
    @DisplayName("1. Lecturer creates assignment successfully")
    void testCreateAssignmentSuccess() {
        AssignmentForm form = new AssignmentForm();
        form.setClassSectionId(100L);
        form.setTitle("Lab 2");
        form.setDescription("Hibernate caching");
        form.setDueAt(LocalDateTime.now().plusDays(7));
        form.setMaxScore(new BigDecimal("100.00"));
        form.setSubmissionType(SubmissionType.BOTH);
        form.setStatus(AssignmentStatus.PUBLISHED);

        when(classSectionRepository.findById(100L)).thenReturn(Optional.of(sampleSection));
        when(assignmentRepository.save(any(Assignment.class))).thenReturn(sampleAssignment);

        Assignment created = assignmentService.createAssignment(form, sampleLecturer);

        assertNotNull(created);
        assertEquals(50L, created.getId());
        verify(assignmentRepository).save(any(Assignment.class));
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("2. Student submits assignment with text and file attachment")
    void testSubmitAssignmentSuccess() {
        SubmissionForm form = new SubmissionForm();
        form.setAssignmentId(50L);
        form.setSubmissionText("https://github.com/student/lab1");
        form.setFile(new MockMultipartFile("file", "lab1-report.pdf", "application/pdf", "%PDF-1.7\nTest content".getBytes()));

        when(assignmentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(sampleAssignment));
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(1L, 100L)).thenReturn(true);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(submissionRepository.findByAssignmentIdAndStudentId(50L, 1L)).thenReturn(Optional.empty());

        AssignmentSubmission savedMock = new AssignmentSubmission(sampleAssignment, sampleStudent, form.getSubmissionText(),
                "uuid.pdf", "lab1-report.pdf", 100L, "application/pdf", SubmissionStatus.SUBMITTED);
        savedMock.setId(10L);
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenReturn(savedMock);

        AssignmentSubmission result = submissionService.submitAssignment(1L, form);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        verify(submissionRepository).save(any(AssignmentSubmission.class));
    }

    @Test
    @DisplayName("3. Reject submission if student is not enrolled in the class section")
    void testRejectNonEnrolledStudentSubmission() {
        SubmissionForm form = new SubmissionForm();
        form.setAssignmentId(50L);

        when(assignmentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(sampleAssignment));
        // Student is NOT enrolled:
        when(enrollmentRepository.existsByStudentIdAndClassSectionId(99L, 100L)).thenReturn(false);

        assertThrows(AccessDeniedException.class, () ->
                submissionService.submitAssignment(99L, form));

        verify(submissionRepository, never()).save(any());
    }

    @Test
    @DisplayName("4. Secure file upload rejects disallowed extensions (.exe) and path traversal")
    void testRejectInvalidFileUpload() {
        MockMultipartFile exeFile = new MockMultipartFile("file", "exploit.exe", "application/octet-stream", "bad".getBytes());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                fileStorageService.storeFile(exeFile));

        assertTrue(ex.getMessage().contains("Disallowed file type"));

        MockMultipartFile traversalFile = new MockMultipartFile("file", "../../../boot.ini", "application/pdf", "bad".getBytes());
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () ->
                fileStorageService.storeFile(traversalFile));

        assertTrue(ex2.getMessage().contains("Invalid filename sequence"));
    }

    @Test
    @DisplayName("5. Lecturer grades authorized submission within maxScore")
    void testGradeSubmissionSuccess() {
        AssignmentSubmission submission = new AssignmentSubmission(sampleAssignment, sampleStudent, "Text", null, null, null, null, SubmissionStatus.SUBMITTED);
        submission.setId(10L);

        when(submissionRepository.findById(10L)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(any(AssignmentSubmission.class))).thenReturn(submission);

        AssignmentSubmission graded = submissionService.gradeSubmission(10L, new BigDecimal("92.50"), "Well done!", "lecturer");

        assertEquals(new BigDecimal("92.50"), graded.getGrade());
        assertEquals("Well done!", graded.getFeedback());
        assertEquals(SubmissionStatus.GRADED, graded.getStatus());
        verify(auditLogRepository).save(any(AcademicAuditLog.class));
    }

    @Test
    @DisplayName("6. Reject grade exceeding assignment max score")
    void testRejectGradeAboveMax() {
        AssignmentSubmission submission = new AssignmentSubmission(sampleAssignment, sampleStudent, "Text", null, null, null, null, SubmissionStatus.SUBMITTED);
        submission.setId(10L);

        when(submissionRepository.findById(10L)).thenReturn(Optional.of(submission));

        assertThrows(IllegalArgumentException.class, () ->
                submissionService.gradeSubmission(10L, new BigDecimal("120.00"), "Too high", "lecturer"));
    }

    @Test
    @DisplayName("7. Verify download permission blocks unauthorized student from downloading another's work")
    void testDownloadPermissionEnforcement() {
        AssignmentSubmission submission = new AssignmentSubmission(sampleAssignment, sampleStudent, "Text", "file.pdf", "file.pdf", 100L, "application/pdf", SubmissionStatus.SUBMITTED);

        // Student 99 attempting to download student 1's submission should be denied:
        assertThrows(AccessDeniedException.class, () ->
                submissionService.verifyDownloadPermission(submission, 99L, false));

        // Student 1 downloading own submission should succeed:
        assertDoesNotThrow(() ->
                submissionService.verifyDownloadPermission(submission, 1L, false));

        // Staff downloading should succeed:
        assertDoesNotThrow(() ->
                submissionService.verifyDownloadPermission(submission, null, true));
    }
}
