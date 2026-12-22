package com.sums.university.service;

import com.sums.university.dto.assignments.LecturerSubmissionReviewDTO;
import com.sums.university.dto.assignments.SubmissionForm;
import com.sums.university.dto.submissions.*;
import com.sums.university.entity.*;
import com.sums.university.exception.SubmissionDeadlineException;
import com.sums.university.exception.SubmissionNotFoundException;
import com.sums.university.exception.SubmissionValidationException;
import com.sums.university.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubmissionService {

    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final FileStorageService fileStorageService;
    private final AcademicAuditLogRepository auditLogRepository;

    private SubmissionDeadlineService deadlineService;
    private SubmissionFileService fileService;
    private SubmissionAttemptService attemptService;
    private SubmissionNotificationService notificationService;
    private SubmissionGradingService gradingService;
    private SubmissionReviewService reviewService;
    private GradePublicationRepository publicationRepository;
    private AssignmentExtensionRepository extensionRepository;

    public SubmissionService(AssignmentSubmissionRepository submissionRepository,
                             AssignmentRepository assignmentRepository,
                             EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             FileStorageService fileStorageService,
                             AcademicAuditLogRepository auditLogRepository) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.fileStorageService = fileStorageService;
        this.auditLogRepository = auditLogRepository;
    }

    @Autowired
    public void setExtendedDependencies(SubmissionDeadlineService deadlineService,
                                       SubmissionFileService fileService,
                                       SubmissionAttemptService attemptService,
                                       SubmissionNotificationService notificationService,
                                       SubmissionGradingService gradingService,
                                       SubmissionReviewService reviewService,
                                       GradePublicationRepository publicationRepository,
                                       AssignmentExtensionRepository extensionRepository) {
        this.deadlineService = deadlineService;
        this.fileService = fileService;
        this.attemptService = attemptService;
        this.notificationService = notificationService;
        this.gradingService = gradingService;
        this.reviewService = reviewService;
        this.publicationRepository = publicationRepository;
        this.extensionRepository = extensionRepository;
    }

    // ==========================================
    // BACKWARD-COMPATIBLE METHODS (PRESERVED)
    // ==========================================

    public AssignmentSubmission submitAssignment(Long studentId, SubmissionForm form) {
        Assignment assignment = assignmentRepository.findByIdWithDetails(form.getAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found with ID: " + form.getAssignmentId()));

        Long sectionId = assignment.getClassSection().getId();

        if (!enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, sectionId)) {
            throw new AccessDeniedException("Unauthorized: You are not enrolled in the class section for this assignment.");
        }

        if (assignment.getStatus() == AssignmentStatus.CLOSED || assignment.getStatus() == AssignmentStatus.ARCHIVED) {
            throw new IllegalStateException("Assignment submission window is closed.");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student record not found"));

        FileStorageService.StoredFileResult fileResult = null;
        if (form.getFile() != null && !form.getFile().isEmpty() && fileStorageService != null) {
            fileResult = fileStorageService.storeFile(form.getFile());
        }

        LocalDateTime now = (deadlineService != null ? deadlineService.now() : LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE));
        SubmissionStatus status = (assignment.getDueAt() != null && now.isAfter(assignment.getDueAt()))
                ? SubmissionStatus.LATE
                : SubmissionStatus.SUBMITTED;

        Optional<AssignmentSubmission> existingOpt = submissionRepository.findByAssignmentIdAndStudentId(form.getAssignmentId(), studentId);
        AssignmentSubmission submission;

        if (existingOpt.isPresent()) {
            submission = existingOpt.get();
            submission.setSubmissionText(form.getSubmissionText());
            if (fileResult != null) {
                submission.setFilePath(fileResult.getStorageFilename());
                submission.setOriginalFileName(fileResult.getOriginalFilename());
                submission.setFileSizeBytes(fileResult.getFileSizeBytes());
                submission.setContentType(fileResult.getContentType());
            }
            submission.setSubmittedAt(now);
            submission.setLastSubmittedAt(now);
            submission.setStatus(status);
            submission.setLate(status == SubmissionStatus.LATE);
        } else {
            submission = new AssignmentSubmission(
                    assignment,
                    student,
                    form.getSubmissionText(),
                    fileResult != null ? fileResult.getStorageFilename() : null,
                    fileResult != null ? fileResult.getOriginalFilename() : null,
                    fileResult != null ? fileResult.getFileSizeBytes() : null,
                    fileResult != null ? fileResult.getContentType() : null,
                    status
            );
            submission.setFirstSubmittedAt(now);
            submission.setLastSubmittedAt(now);
            submission.setLate(status == SubmissionStatus.LATE);
        }

        AssignmentSubmission saved = submissionRepository.save(submission);

        auditLogRepository.save(new AcademicAuditLog(
                student.getStudentCode(),
                "ASSIGNMENT_SUBMITTED",
                "AssignmentSubmission",
                saved.getId(),
                "Student " + student.getStudentCode() + " submitted assignment '" + assignment.getTitle() + "' (Status: " + status + ")",
                "127.0.0.1"
        ));

        return saved;
    }

    @org.springframework.security.access.prepost.PreAuthorize("@academicAccess.canManageSubmission(authentication, #submissionId)")
    public AssignmentSubmission gradeSubmission(Long submissionId, BigDecimal grade, String feedback, String lecturerUsername) {
        AssignmentSubmission submission = getSubmissionById(submissionId);
        BigDecimal maxScore = submission.getAssignment() != null && submission.getAssignment().getMaxScore() != null
                ? submission.getAssignment().getMaxScore()
                : BigDecimal.valueOf(100);

        if (grade != null) {
            if (grade.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Grade cannot be negative.");
            }
            if (grade.compareTo(maxScore) > 0) {
                throw new IllegalArgumentException("Grade (" + grade + ") cannot exceed maximum score (" + maxScore + ").");
            }
        }

        submission.setGrade(grade);
        submission.setFeedback(feedback);
        submission.setGradedBy(lecturerUsername);
        submission.setGradedAt((deadlineService != null ? deadlineService.now() : LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE)));
        submission.setStatus(SubmissionStatus.GRADED);

        AssignmentSubmission saved = submissionRepository.save(submission);

        auditLogRepository.save(new AcademicAuditLog(
                lecturerUsername != null ? lecturerUsername : "SYSTEM",
                "SUBMISSION_GRADED",
                "AssignmentSubmission",
                saved.getId(),
                "Graded submission ID " + submissionId + " with score: " + grade + " / " + maxScore,
                "127.0.0.1"
        ));

        return saved;
    }

    @Transactional(readOnly = true)
    public AssignmentSubmission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<LecturerSubmissionReviewDTO> getAssignmentSubmissions(Long assignmentId) {
        return submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(assignmentId).stream()
                .map(LecturerSubmissionReviewDTO::new)
                .collect(Collectors.toList());
    }

    public void verifyDownloadPermission(AssignmentSubmission submission, Long currentStudentId, boolean isStaff) {
        if (isStaff) {
            return;
        }
        if (currentStudentId == null || submission.getStudent() == null || !currentStudentId.equals(submission.getStudent().getId())) {
            throw new AccessDeniedException("Unauthorized: You do not have permission to download this student submission.");
        }
    }

    // ==========================================
    // PHASE 6 STEP 8 WORKFLOW METHODS
    // ==========================================

    /**
     * Saves a draft submission without finalizing.
     */
    public AssignmentSubmission saveDraft(Long studentId, Long assignmentId, String submissionText, List<MultipartFile> files) {
        Assignment assignment = assignmentRepository.findByIdWithDetails(assignmentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Assignment not found with ID: " + assignmentId));

        validateStudentEnrollment(studentId, assignment);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Student not found with ID: " + studentId));

        LocalDateTime effectiveDue = deadlineService != null
                ? deadlineService.resolveEffectiveDueAt(assignment, studentId)
                : assignment.getDueAt();
        LocalDateTime effectiveClosing = deadlineService != null
                ? deadlineService.resolveEffectiveClosingAt(assignment, studentId)
                : assignment.getClosingAt();

        LocalDateTime now = (deadlineService != null ? deadlineService.now() : LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE));
        if (effectiveClosing != null && now.isAfter(effectiveClosing)) {
            throw new SubmissionDeadlineException("Cannot save draft: Submissions closed at " + effectiveClosing);
        }

        boolean isLate = effectiveDue != null && now.isAfter(effectiveDue);

        AssignmentSubmission submission = submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId)
                .orElseGet(() -> {
                    AssignmentSubmission s = new AssignmentSubmission();
                    s.setAssignment(assignment);
                    s.setStudent(student);
                    s.setStatus(SubmissionStatus.DRAFT);
                    s.setCurrentAttemptNumber(1);
                    return s;
                });

        submission.setSubmissionText(submissionText);
        submission.setStatus(SubmissionStatus.DRAFT);
        submission = submissionRepository.save(submission);

        if (attemptService != null) {
            AssignmentSubmissionAttempt draftAttempt = attemptService.getOrCreateDraftAttempt(submission, effectiveDue, isLate);
            draftAttempt.setSubmittedText(submissionText);

            // Store files if present
            if (files != null && fileService != null) {
                for (MultipartFile file : files) {
                    if (file != null && !file.isEmpty()) {
                        var fileResult = fileService.storeSubmissionFile(file, student.getStudentCode());
                        attemptService.addAttachmentToAttempt(draftAttempt, fileResult);

                        // Sync submission-level fields for legacy compatibility
                        submission.setFilePath(fileResult.getStoredFilename());
                        submission.setOriginalFileName(fileResult.getOriginalFilename());
                        submission.setFileSizeBytes(fileResult.getFileSizeBytes());
                        submission.setContentType(fileResult.getContentType());
                    }
                }
            }
        }

        return submissionRepository.save(submission);
    }

    /**
     * Formally submits student work (or delegates to saveDraft if isDraft=true).
     */
    public AssignmentSubmission submitWork(Long studentId, Long assignmentId, String text,
                                          List<MultipartFile> files, boolean isDraft, boolean confirmSubmission) {
        if (isDraft) {
            return saveDraft(studentId, assignmentId, text, files);
        }

        Assignment assignment = assignmentRepository.findByIdWithDetails(assignmentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Assignment not found with ID: " + assignmentId));

        validateStudentEnrollment(studentId, assignment);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Student not found with ID: " + studentId));

        boolean isLate = deadlineService != null
                ? deadlineService.validateSubmissionWindow(assignment, studentId)
                : (assignment.getDueAt() != null && (deadlineService != null ? deadlineService.now() : LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE)).isAfter(assignment.getDueAt()));

        // Validate submission content requirements based on assignment SubmissionType
        validateSubmissionRequirements(assignment, text, files, studentId);

        LocalDateTime now = (deadlineService != null ? deadlineService.now() : LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE));
        LocalDateTime effectiveDue = deadlineService != null
                ? deadlineService.resolveEffectiveDueAt(assignment, studentId)
                : assignment.getDueAt();

        SubmissionStatus finalStatus = isLate ? SubmissionStatus.LATE_SUBMITTED : SubmissionStatus.SUBMITTED;

        Optional<AssignmentSubmission> existingOpt = submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId);
        AssignmentSubmission submission;

        if (existingOpt.isPresent()) {
            submission = existingOpt.get();
            submission.setSubmissionText(text);
            submission.setStatus(finalStatus);
            submission.setLate(isLate);
            submission.setLastSubmittedAt(now);
            if (submission.getFirstSubmittedAt() == null) {
                submission.setFirstSubmittedAt(now);
            }
        } else {
            submission = new AssignmentSubmission();
            submission.setAssignment(assignment);
            submission.setStudent(student);
            submission.setSubmissionText(text);
            submission.setStatus(finalStatus);
            submission.setLate(isLate);
            submission.setSubmittedAt(now);
            submission.setFirstSubmittedAt(now);
            submission.setLastSubmittedAt(now);
            submission.setCurrentAttemptNumber(1);
        }

        submission = submissionRepository.save(submission);

        if (attemptService != null) {
            AssignmentSubmissionAttempt attempt = attemptService.finalizeAttempt(submission, text, effectiveDue, isLate);
            submission.setCurrentAttemptNumber(attempt.getAttemptNumber());

            if (files != null && fileService != null) {
                for (MultipartFile file : files) {
                    if (file != null && !file.isEmpty()) {
                        var fileResult = fileService.storeSubmissionFile(file, student.getStudentCode());
                        attemptService.addAttachmentToAttempt(attempt, fileResult);

                        submission.setFilePath(fileResult.getStoredFilename());
                        submission.setOriginalFileName(fileResult.getOriginalFilename());
                        submission.setFileSizeBytes(fileResult.getFileSizeBytes());
                        submission.setContentType(fileResult.getContentType());
                    }
                }
            }
        }

        AssignmentSubmission saved = submissionRepository.save(submission);

        // Notify Lecturer
        if (notificationService != null) {
            notificationService.notifySubmissionReceived(saved);
        }

        // Audit Log
        auditLogRepository.save(new AcademicAuditLog(
                student.getStudentCode(),
                "ASSIGNMENT_SUBMITTED",
                "AssignmentSubmission",
                saved.getId(),
                "Student " + student.getStudentCode() + " submitted assignment '" + assignment.getTitle() + "' (Attempt #" + saved.getCurrentAttemptNumber() + ", Status: " + finalStatus + ")",
                "127.0.0.1"
        ));

        return saved;
    }

    /**
     * Resubmits an updated attempt for an existing submission.
     */
    public AssignmentSubmission resubmitWork(Long studentId, Long submissionId, String text,
                                            List<MultipartFile> files, boolean confirmSubmission) {
        AssignmentSubmission submission = submissionRepository.findByIdWithDetails(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + submissionId));

        if (!submission.getStudent().getId().equals(studentId)) {
            throw new AccessDeniedException("Unauthorized: You do not own this submission.");
        }

        Assignment assignment = submission.getAssignment();
        return submitWork(studentId, assignment.getId(), text, files, false, confirmSubmission);
    }

    /**
     * Retrieves submission details with attempt history and grade privacy checks.
     */
    @Transactional(readOnly = true)
    public SubmissionDetailsDTO getSubmissionDetails(Long submissionId, Long requestingStudentId, boolean isStaff) {
        AssignmentSubmission submission = submissionRepository.findByIdWithDetails(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + submissionId));

        if (!isStaff) {
            if (requestingStudentId == null || !requestingStudentId.equals(submission.getStudent().getId())) {
                throw new AccessDeniedException("Unauthorized: You cannot view another student's submission.");
            }
        }

        boolean isGradePublished = false;
        if (submission.getAssignment() != null && submission.getAssignment().getClassSection() != null && publicationRepository != null) {
            Optional<GradePublication> pub = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(
                    submission.getAssignment().getClassSection().getId()
            );
            isGradePublished = pub.isPresent() && pub.get().getStatus() == PublicationStatus.PUBLISHED;
        }

        SubmissionDetailsDTO dto = new SubmissionDetailsDTO(submission, !isStaff, isGradePublished);

        // Determine if student can resubmit
        boolean canResubmit = false;
        if (!isStaff && submission.getAssignment() != null) {
            boolean isClosed = submission.getAssignment().getStatus() == AssignmentStatus.CLOSED
                    || submission.getAssignment().getStatus() == AssignmentStatus.ARCHIVED;
            boolean isReturned = submission.getStatus() == SubmissionStatus.RETURNED_FOR_REVISION;
            canResubmit = !isClosed || isReturned;
        }
        dto.setCanResubmit(canResubmit);

        return dto;
    }

    /**
     * Retrieves all student submissions for tracking view (`/student/submissions`).
     */
    @Transactional(readOnly = true)
    public List<StudentSubmissionDTO> getStudentSubmissions(Long studentId, String filter) {
        List<AssignmentSubmission> list = submissionRepository.findStudentSubmissionsWithDetails(studentId);

        if (filter != null && !filter.isBlank() && !"ALL".equalsIgnoreCase(filter)) {
            list = list.stream().filter(s -> {
                if ("DRAFT".equalsIgnoreCase(filter)) return s.getStatus() == SubmissionStatus.DRAFT;
                if ("SUBMITTED".equalsIgnoreCase(filter)) return s.getStatus().isSubmitted();
                if ("LATE".equalsIgnoreCase(filter)) return s.isLate();
                if ("RETURNED".equalsIgnoreCase(filter)) return s.getStatus().isReturned();
                if ("GRADED".equalsIgnoreCase(filter)) return s.getStatus() == SubmissionStatus.GRADED;
                return true;
            }).toList();
        }

        return list.stream().map(sub -> {
            boolean isGradePublished = false;
            if (sub.getAssignment() != null && sub.getAssignment().getClassSection() != null && publicationRepository != null) {
                Optional<GradePublication> pub = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(
                        sub.getAssignment().getClassSection().getId()
                );
                isGradePublished = pub.isPresent() && pub.get().getStatus() == PublicationStatus.PUBLISHED;
            }
            return new StudentSubmissionDTO(sub, isGradePublished);
        }).toList();
    }

    /**
     * Retrieves all submissions for an assignment for lecturer review.
     */
    @Transactional(readOnly = true)
    public List<LecturerSubmissionDTO> getAssignmentSubmissionsForLecturer(Long assignmentId, Long lecturerId,
                                                                         boolean isAdmin, String statusFilter,
                                                                         String search) {
        Assignment assignment = assignmentRepository.findByIdWithDetails(assignmentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Assignment not found with ID: " + assignmentId));

        if (!isAdmin && assignment.getClassSection() != null && assignment.getClassSection().getLecturer() != null) {
            if (!assignment.getClassSection().getLecturer().getId().equals(lecturerId)) {
                throw new AccessDeniedException("Unauthorized: You do not teach this class section.");
            }
        }

        List<AssignmentSubmission> submissions = submissionRepository.findByAssignmentIdWithStudent(assignmentId);

        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            submissions = submissions.stream().filter(s -> {
                if ("GRADED".equalsIgnoreCase(statusFilter)) return s.getStatus() == SubmissionStatus.GRADED;
                if ("UNGRADED".equalsIgnoreCase(statusFilter)) return s.getStatus() != SubmissionStatus.GRADED;
                if ("LATE".equalsIgnoreCase(statusFilter)) return s.isLate();
                if ("RETURNED".equalsIgnoreCase(statusFilter)) return s.getStatus().isReturned();
                return true;
            }).toList();
        }

        if (search != null && !search.isBlank()) {
            String lower = search.toLowerCase();
            submissions = submissions.stream().filter(s ->
                    (s.getStudent().getStudentCode() != null && s.getStudent().getStudentCode().toLowerCase().contains(lower)) ||
                    (s.getStudent().getDisplayName() != null && s.getStudent().getDisplayName().toLowerCase().contains(lower))
            ).toList();
        }

        return submissions.stream().map(LecturerSubmissionDTO::new).toList();
    }

    /**
     * Grants an individual extension to a student.
     */
    public AssignmentExtension grantExtension(Long assignmentId, Long studentId, LocalDateTime dueAt,
                                             LocalDateTime closingAt, String approvedBy, String reason) {
        Assignment assignment = assignmentRepository.findByIdWithDetails(assignmentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Assignment not found with ID: " + assignmentId));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Student not found with ID: " + studentId));

        AssignmentExtension ext = extensionRepository != null
                ? extensionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId).orElse(new AssignmentExtension())
                : new AssignmentExtension();

        ext.setAssignment(assignment);
        ext.setStudent(student);
        ext.setExtendedDueAt(dueAt);
        ext.setExtendedClosingAt(closingAt);
        ext.setApprovedBy(approvedBy);
        ext.setReason(reason);
        ext.setApprovedAt((deadlineService != null ? deadlineService.now() : LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE)));

        AssignmentExtension saved = extensionRepository != null ? extensionRepository.save(ext) : ext;

        auditLogRepository.save(new AcademicAuditLog(
                approvedBy,
                "ASSIGNMENT_EXTENSION_GRANTED",
                "AssignmentExtension",
                saved.getId(),
                "Granted deadline extension for student " + student.getStudentCode() + " on assignment '" + assignment.getTitle() + "' to " + dueAt,
                "127.0.0.1"
        ));

        return saved;
    }

    private void validateStudentEnrollment(Long studentId, Assignment assignment) {
        if (assignment == null || assignment.getClassSection() == null) {
            throw new SubmissionValidationException("Assignment does not have an associated class section.");
        }
        Long sectionId = assignment.getClassSection().getId();
        if (!enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, sectionId)) {
            throw new AccessDeniedException("Unauthorized: You are not enrolled in the class section for this assignment.");
        }
    }

    private void validateSubmissionRequirements(Assignment assignment, String text, List<MultipartFile> files, Long studentId) {
        SubmissionType type = assignment.getSubmissionType();
        if (type == null) return;

        boolean hasText = text != null && !text.trim().isEmpty();
        boolean hasNewFiles = files != null && files.stream().anyMatch(f -> f != null && !f.isEmpty());

        // Check if existing attempt already has files
        boolean hasExistingFiles = false;
        Optional<AssignmentSubmission> existing = submissionRepository.findByAssignmentIdAndStudentId(assignment.getId(), studentId);
        if (existing.isPresent()) {
            AssignmentSubmissionAttempt latest = existing.get().getLatestAttempt();
            if (latest != null && latest.getAttachments() != null && !latest.getAttachments().isEmpty()) {
                hasExistingFiles = true;
            } else if (existing.get().getFilePath() != null && !existing.get().getFilePath().isBlank()) {
                hasExistingFiles = true;
            }
        }
        boolean hasFiles = hasNewFiles || hasExistingFiles;

        switch (type) {
            case ONLINE_TEXT -> {
                if (!hasText) {
                    throw new SubmissionValidationException("Text content is required for this online text assignment.");
                }
            }
            case FILE_UPLOAD -> {
                if (!hasFiles) {
                    throw new SubmissionValidationException("At least one file attachment is required for this assignment.");
                }
            }
            case BOTH -> {
                if (!hasText) {
                    throw new SubmissionValidationException("Written text content is required for this assignment.");
                }
                if (!hasFiles) {
                    throw new SubmissionValidationException("A file attachment is required for this assignment.");
                }
            }
            default -> {}
        }
    }
}
