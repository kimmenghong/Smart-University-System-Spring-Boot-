package com.sums.university.service;

import com.sums.university.dto.assignments.*;
import com.sums.university.entity.*;
import com.sums.university.exception.AssignmentAccessDeniedException;
import com.sums.university.exception.AssignmentNotFoundException;
import com.sums.university.exception.AssignmentValidationException;
import com.sums.university.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AssignmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final ClassSectionRepository classSectionRepository;
    private final AcademicAuditLogRepository auditLogRepository;
    private final AssignmentDeadlineService deadlineService;
    private final AssignmentPublicationService publicationService;
    private final AssignmentAttachmentService attachmentService;
    private final AssessmentRepository assessmentRepository;

    @Autowired
    public AssignmentService(AssignmentRepository assignmentRepository,
                             AssignmentSubmissionRepository submissionRepository,
                             ClassSectionRepository classSectionRepository,
                             AcademicAuditLogRepository auditLogRepository,
                             AssignmentDeadlineService deadlineService,
                             @Autowired(required = false) AssignmentPublicationService publicationService,
                             @Autowired(required = false) AssignmentAttachmentService attachmentService,
                             @Autowired(required = false) AssessmentRepository assessmentRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.classSectionRepository = classSectionRepository;
        this.auditLogRepository = auditLogRepository;
        this.deadlineService = deadlineService != null ? deadlineService : new AssignmentDeadlineService();
        this.publicationService = publicationService;
        this.attachmentService = attachmentService;
        this.assessmentRepository = assessmentRepository;
    }

    public AssignmentService(AssignmentRepository assignmentRepository,
                             AssignmentSubmissionRepository submissionRepository,
                             ClassSectionRepository classSectionRepository,
                             AcademicAuditLogRepository auditLogRepository) {
        this(assignmentRepository, submissionRepository, classSectionRepository, auditLogRepository,
             new AssignmentDeadlineService(), null, null, null);
    }

    public Assignment createAssignment(AssignmentForm form, User lecturer) {
        validateAssignmentForm(form, lecturer);

        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new AssignmentNotFoundException("Class section not found with ID: " + form.getClassSectionId()));

        Assessment assessment = null;
        if (form.getAssessmentId() != null && assessmentRepository != null) {
            assessment = assessmentRepository.findById(form.getAssessmentId()).orElse(null);
        }

        Assignment assignment = new Assignment(
                section,
                form.getTitle().trim(),
                form.getDescription(),
                form.getInstructions() != null ? form.getInstructions() : form.getDescription(),
                form.getAssignmentType() != null ? form.getAssignmentType() : AssignmentType.HOMEWORK,
                form.getOpeningAt(),
                form.getDueAt(),
                form.getClosingAt(),
                form.getMaxScore(),
                form.getSubmissionType(),
                form.getStatus() != null ? form.getStatus() : AssignmentStatus.DRAFT,
                form.getAllowLateSubmission(),
                form.getLatePolicyCode(),
                assessment,
                lecturer
        );

        if (assignment.getStatus() == AssignmentStatus.PUBLISHED) {
            assignment.setPublishedBy(lecturer);
            assignment.setPublishedAt(deadlineService.now());
        }

        Assignment saved = assignmentRepository.save(assignment);

        // Process attachments if any
        if (form.getResourceFiles() != null && !form.getResourceFiles().isEmpty() && attachmentService != null) {
            for (var file : form.getResourceFiles()) {
                if (file != null && !file.isEmpty()) {
                    try {
                        attachmentService.uploadAttachment(saved.getId(), file, lecturer);
                    } catch (Exception e) {
                        log.warn("Failed to upload attachment during assignment creation: {}", e.getMessage());
                    }
                }
            }
        }

        if (auditLogRepository != null) {
            auditLogRepository.save(new AcademicAuditLog(
                    lecturer != null ? lecturer.getUsername() : "SYSTEM",
                    "ASSIGNMENT_CREATED",
                    "Assignment",
                    saved.getId(),
                    "Created assignment '" + saved.getTitle() + "' for section " + section.getDisplayName(),
                    "127.0.0.1"
            ));
        }

        return saved;
    }

    public Assignment updateAssignment(Long id, AssignmentForm form, User lecturer) {
        Assignment assignment = getAssignmentById(id);

        boolean isAdmin = lecturer != null && lecturer.getRole() != null && "ROLE_ADMIN".equals(lecturer.getRole().getName());
        boolean isOwner = lecturer != null && assignment.getClassSection() != null
                && assignment.getClassSection().getLecturer() != null
                && assignment.getClassSection().getLecturer().getId().equals(lecturer.getId());

        if (!isAdmin && !isOwner) {
            throw new AssignmentAccessDeniedException("You are not authorized to edit this assignment.");
        }

        if (!assignment.getStatus().isEditable() && !isAdmin) {
            throw new AssignmentValidationException("Cannot edit assignment in status: " + assignment.getStatus());
        }

        validateAssignmentForm(form, lecturer);

        assignment.setTitle(form.getTitle().trim());
        assignment.setDescription(form.getDescription());
        assignment.setInstructions(form.getInstructions() != null ? form.getInstructions() : form.getDescription());
        assignment.setAssignmentType(form.getAssignmentType() != null ? form.getAssignmentType() : AssignmentType.HOMEWORK);
        assignment.setOpeningAt(form.getOpeningAt());
        assignment.setDueAt(form.getDueAt());
        assignment.setClosingAt(form.getClosingAt());
        assignment.setMaxScore(form.getMaxScore());
        assignment.setSubmissionType(form.getSubmissionType());
        assignment.setAllowLateSubmission(form.getAllowLateSubmission());
        assignment.setLatePolicyCode(form.getLatePolicyCode());

        if (form.getAssessmentId() != null && assessmentRepository != null) {
            assessmentRepository.findById(form.getAssessmentId()).ifPresent(assignment::setAssessment);
        } else if (form.getAssessmentId() == null) {
            assignment.setAssessment(null);
        }

        if (form.getStatus() != null && form.getStatus() != assignment.getStatus()) {
            assignment.setStatus(form.getStatus());
            if (form.getStatus() == AssignmentStatus.PUBLISHED && assignment.getPublishedAt() == null) {
                assignment.setPublishedBy(lecturer);
                assignment.setPublishedAt(deadlineService.now());
            }
        }

        Assignment updated = assignmentRepository.save(assignment);

        // Upload new attachments if provided
        if (form.getResourceFiles() != null && !form.getResourceFiles().isEmpty() && attachmentService != null) {
            for (var file : form.getResourceFiles()) {
                if (file != null && !file.isEmpty()) {
                    try {
                        attachmentService.uploadAttachment(updated.getId(), file, lecturer);
                    } catch (Exception e) {
                        log.warn("Failed to upload attachment during update: {}", e.getMessage());
                    }
                }
            }
        }

        if (auditLogRepository != null) {
            auditLogRepository.save(new AcademicAuditLog(
                    lecturer != null ? lecturer.getUsername() : "SYSTEM",
                    "ASSIGNMENT_UPDATED",
                    "Assignment",
                    updated.getId(),
                    "Updated assignment ID: " + id,
                    "127.0.0.1"
            ));
        }

        return updated;
    }

    public void validateAssignmentForm(AssignmentForm form, User lecturer) {
        if (form == null) {
            throw new AssignmentValidationException("Assignment form cannot be null.");
        }
        if (form.getTitle() == null || form.getTitle().trim().isBlank()) {
            throw new AssignmentValidationException("Assignment title is required.");
        }
        if (form.getTitle().length() > 200) {
            throw new AssignmentValidationException("Assignment title must not exceed 200 characters.");
        }
        if (form.getClassSectionId() == null) {
            throw new AssignmentValidationException("Class section is required.");
        }

        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new AssignmentValidationException("Class section not found with ID: " + form.getClassSectionId()));

        boolean isAdmin = lecturer != null && lecturer.getRole() != null && "ROLE_ADMIN".equals(lecturer.getRole().getName());
        if (!isAdmin && lecturer != null && section.getLecturer() != null && !section.getLecturer().getId().equals(lecturer.getId())) {
            throw new AssignmentAccessDeniedException("You are not the assigned lecturer for class section: " + section.getDisplayName());
        }

        if (form.getDueAt() == null) {
            throw new AssignmentValidationException("Due date and time is required.");
        }

        if (form.getOpeningAt() != null && form.getOpeningAt().isAfter(form.getDueAt())) {
            throw new AssignmentValidationException("Opening date cannot exceed the submission deadline.");
        }

        if (form.getClosingAt() != null && form.getClosingAt().isBefore(form.getDueAt())) {
            throw new AssignmentValidationException("Closing date cannot be earlier than the submission deadline.");
        }

        if (form.getMaxScore() != null && form.getMaxScore().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new AssignmentValidationException("Maximum score must be greater than zero.");
        }
    }

    @Transactional(readOnly = true)
    public Assignment getAssignmentById(Long id) {
        return assignmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new AssignmentNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public AssignmentDetailsDTO getAssignmentDetails(Long id, User currentUser, Long studentId) {
        Assignment assignment = getAssignmentById(id);
        AssignmentDeadlineState state = deadlineService.calculateDeadlineState(assignment);

        boolean isAdmin = currentUser != null && currentUser.getRole() != null && "ROLE_ADMIN".equals(currentUser.getRole().getName());
        boolean isOwner = currentUser != null && assignment.getClassSection() != null
                && assignment.getClassSection().getLecturer() != null
                && assignment.getClassSection().getLecturer().getId().equals(currentUser.getId());
        boolean canEdit = isAdmin || isOwner;

        long totalSubs = submissionRepository != null ? submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(id).size() : 0L;
        long gradedSubs = submissionRepository != null ? submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(id).stream()
                .filter(s -> s.getGrade() != null).count() : 0L;

        return new AssignmentDetailsDTO(assignment, state, totalSubs, gradedSubs, canEdit);
    }

    @Transactional(readOnly = true)
    public List<StudentHomeworkDTO> getStudentHomeworkList(Long studentId, String filter) {
        if (studentId == null) {
            return Collections.emptyList();
        }

        List<Assignment> publishedList = assignmentRepository.findPublishedAssignmentsForStudent(studentId);
        List<AssignmentSubmission> submissions = submissionRepository != null
                ? submissionRepository.findStudentSubmissionsWithDetails(studentId)
                : Collections.emptyList();

        Map<Long, AssignmentSubmission> subMap = submissions.stream()
                .collect(Collectors.toMap(s -> s.getAssignment().getId(), s -> s, (s1, s2) -> s1));

        LocalDateTime now = deadlineService.now();
        List<StudentHomeworkDTO> list = new ArrayList<>();

        for (Assignment a : publishedList) {
            AssignmentSubmission sub = subMap.get(a.getId());
            AssignmentDeadlineState state = deadlineService.calculateDeadlineState(a, now);
            boolean canSubmit = deadlineService.canSubmit(a, now);

            StudentHomeworkDTO dto = new StudentHomeworkDTO(a, sub, state, canSubmit);

            if (filter == null || filter.isBlank() || "ALL".equalsIgnoreCase(filter)) {
                list.add(dto);
            } else if ("UPCOMING".equalsIgnoreCase(filter) && (state == AssignmentDeadlineState.OPEN || state == AssignmentDeadlineState.DUE_SOON)) {
                list.add(dto);
            } else if ("OPEN".equalsIgnoreCase(filter) && state == AssignmentDeadlineState.OPEN) {
                list.add(dto);
            } else if ("DUE_SOON".equalsIgnoreCase(filter) && state == AssignmentDeadlineState.DUE_SOON) {
                list.add(dto);
            } else if ("OVERDUE".equalsIgnoreCase(filter) && (state == AssignmentDeadlineState.OVERDUE || (!dto.isSubmitted() && state == AssignmentDeadlineState.CLOSED))) {
                list.add(dto);
            } else if ("CLOSED".equalsIgnoreCase(filter) && state == AssignmentDeadlineState.CLOSED) {
                list.add(dto);
            } else if ("PENDING".equalsIgnoreCase(filter) && !dto.isSubmitted()) {
                list.add(dto);
            } else if ("SUBMITTED".equalsIgnoreCase(filter) && dto.isSubmitted()) {
                list.add(dto);
            }
        }

        return list;
    }

    @Transactional(readOnly = true)
    public List<AssignmentCalendarEventDTO> getStudentCalendarEvents(Long studentId) {
        if (studentId == null) {
            return Collections.emptyList();
        }

        List<Assignment> publishedList = assignmentRepository.findPublishedAssignmentsForStudent(studentId);
        List<AssignmentSubmission> submissions = submissionRepository != null
                ? submissionRepository.findStudentSubmissionsWithDetails(studentId)
                : Collections.emptyList();

        Set<Long> submittedAssignmentIds = submissions.stream()
                .map(s -> s.getAssignment().getId())
                .collect(Collectors.toSet());

        // Map course codes to specific colors
        String[] colors = {"#0d6efd", "#198754", "#6f42c1", "#fd7e14", "#d63384", "#0dcaf0", "#20c997"};
        Map<String, String> courseColorMap = new HashMap<>();

        LocalDateTime now = deadlineService.now();
        List<AssignmentCalendarEventDTO> events = new ArrayList<>();

        for (Assignment a : publishedList) {
            String courseCode = a.getClassSection() != null && a.getClassSection().getCourse() != null
                    ? a.getClassSection().getCourse().getCourseCode()
                    : "OTHER";
            courseColorMap.putIfAbsent(courseCode, colors[Math.abs(courseCode.hashCode()) % colors.length]);
            String color = courseColorMap.get(courseCode);

            AssignmentDeadlineState state = deadlineService.calculateDeadlineState(a, now);
            boolean submitted = submittedAssignmentIds.contains(a.getId());

            events.add(new AssignmentCalendarEventDTO(a, state, submitted, color));
        }

        return events;
    }

    @Transactional(readOnly = true)
    public List<AssignmentItemDTO> getStudentAssignments(Long studentId) {
        return getStudentAssignments(studentId, "ALL");
    }

    @Transactional(readOnly = true)
    public List<AssignmentItemDTO> getStudentAssignments(Long studentId, String filter) {
        List<Assignment> publishedList = assignmentRepository.findPublishedAssignmentsForStudent(studentId);
        List<AssignmentSubmission> submissions = submissionRepository != null
                ? submissionRepository.findStudentSubmissionsWithDetails(studentId)
                : Collections.emptyList();
        Map<Long, AssignmentSubmission> subMap = submissions.stream()
                .collect(Collectors.toMap(s -> s.getAssignment().getId(), s -> s, (s1, s2) -> s1));

        LocalDateTime now = deadlineService.now();
        List<AssignmentItemDTO> results = new ArrayList<>();

        for (Assignment a : publishedList) {
            AssignmentSubmission sub = subMap.get(a.getId());
            AssignmentItemDTO item = new AssignmentItemDTO(a, sub, now);

            if (filter == null || filter.isBlank() || "ALL".equalsIgnoreCase(filter)) {
                results.add(item);
            } else if ("PENDING".equalsIgnoreCase(filter) && !item.isSubmitted() && !item.isOverdue()) {
                results.add(item);
            } else if ("SUBMITTED".equalsIgnoreCase(filter) && item.isSubmitted()) {
                results.add(item);
            } else if ("GRADED".equalsIgnoreCase(filter) && item.getGrade() != null) {
                results.add(item);
            } else if ("OVERDUE".equalsIgnoreCase(filter) && item.isOverdue()) {
                results.add(item);
            }
        }

        return results;
    }

    @Transactional(readOnly = true)
    public List<Assignment> getLecturerAssignments(Long lecturerId) {
        return assignmentRepository.findByLecturerId(lecturerId);
    }

    @Transactional(readOnly = true)
    public List<LecturerAssignmentDTO> getLecturerAssignmentDTOs(Long lecturerId) {
        List<Assignment> assignments = assignmentRepository.findByLecturerId(lecturerId);
        LocalDateTime now = deadlineService.now();
        List<LecturerAssignmentDTO> dtos = new ArrayList<>();

        for (Assignment a : assignments) {
            long totalSubs = submissionRepository != null ? submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(a.getId()).size() : 0L;
            long gradedSubs = submissionRepository != null ? submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(a.getId()).stream()
                    .filter(s -> s.getGrade() != null).count() : 0L;
            AssignmentDeadlineState state = deadlineService.calculateDeadlineState(a, now);
            dtos.add(new LecturerAssignmentDTO(a, state, totalSubs, gradedSubs));
        }

        return dtos;
    }

    @Transactional(readOnly = true)
    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<AssignmentSummaryDTO> getFilteredAssignments(AssignmentFilterDTO filter) {
        List<Assignment> list = assignmentRepository.filterAssignments(
                filter.getStatus(),
                filter.getAssignmentType(),
                filter.getSectionId(),
                filter.getCourseId(),
                filter.getLecturerId(),
                filter.getSearch()
        );

        LocalDateTime now = deadlineService.now();
        List<AssignmentSummaryDTO> dtos = new ArrayList<>();

        for (Assignment a : list) {
            AssignmentDeadlineState state = deadlineService.calculateDeadlineState(a, now);
            if (filter.getDeadlineState() == null || filter.getDeadlineState() == state) {
                long subs = submissionRepository != null ? submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(a.getId()).size() : 0L;
                dtos.add(new AssignmentSummaryDTO(a, state, subs));
            }
        }

        return dtos;
    }

    public void deleteAssignment(Long id, User currentUser) {
        Assignment assignment = getAssignmentById(id);

        boolean isAdmin = currentUser != null && currentUser.getRole() != null && "ROLE_ADMIN".equals(currentUser.getRole().getName());
        boolean isOwner = currentUser != null && assignment.getClassSection() != null
                && assignment.getClassSection().getLecturer() != null
                && assignment.getClassSection().getLecturer().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new AssignmentAccessDeniedException("You are not authorized to delete this assignment.");
        }

        long submissionCount = submissionRepository != null ? submissionRepository.findByAssignmentIdOrderBySubmittedAtAsc(id).size() : 0L;
        if (submissionCount > 0) {
            throw new AssignmentValidationException("Cannot delete assignment with existing student submissions. Use Archive or Cancel instead.");
        }

        assignmentRepository.delete(assignment);

        if (auditLogRepository != null) {
            auditLogRepository.save(new AcademicAuditLog(
                    currentUser != null ? currentUser.getUsername() : "SYSTEM",
                    "ASSIGNMENT_DELETED",
                    "Assignment",
                    id,
                    "Deleted assignment '" + assignment.getTitle() + "'",
                    "127.0.0.1"
            ));
        }
    }
}
