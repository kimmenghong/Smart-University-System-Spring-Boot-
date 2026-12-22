package com.sums.university.service;

import com.sums.university.entity.AcademicAuditLog;
import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.User;
import com.sums.university.exception.AssignmentNotFoundException;
import com.sums.university.exception.AssignmentValidationException;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.AssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AssignmentPublicationService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentPublicationService.class);

    private final AssignmentRepository assignmentRepository;
    private final AssignmentDeadlineService deadlineService;
    private final AssignmentNotificationService notificationService;
    private final AcademicAuditLogRepository auditLogRepository;

    public AssignmentPublicationService(AssignmentRepository assignmentRepository,
                                        AssignmentDeadlineService deadlineService,
                                        AssignmentNotificationService notificationService,
                                        AcademicAuditLogRepository auditLogRepository) {
        this.assignmentRepository = assignmentRepository;
        this.deadlineService = deadlineService;
        this.notificationService = notificationService;
        this.auditLogRepository = auditLogRepository;
    }

    public Assignment publishAssignment(Long assignmentId, User publisher) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));

        if (assignment.getStatus() == AssignmentStatus.PUBLISHED) {
            return assignment; // already published
        }

        if (assignment.getStatus() != AssignmentStatus.DRAFT && assignment.getStatus() != AssignmentStatus.SCHEDULED) {
            throw new AssignmentValidationException("Cannot publish assignment in status: " + assignment.getStatus());
        }

        LocalDateTime now = deadlineService.now();
        assignment.setStatus(AssignmentStatus.PUBLISHED);
        assignment.setPublishedBy(publisher);
        assignment.setPublishedAt(now);

        Assignment updated = assignmentRepository.save(assignment);

        auditLogRepository.save(new AcademicAuditLog(
                publisher != null ? publisher.getUsername() : "SYSTEM",
                "ASSIGNMENT_PUBLISHED",
                "Assignment",
                updated.getId(),
                "Published assignment '" + updated.getTitle() + "'",
                "127.0.0.1"
        ));

        try {
            notificationService.notifyAssignmentPublished(updated);
        } catch (Exception e) {
            log.warn("Failed to send publication notifications: {}", e.getMessage());
        }

        return updated;
    }

    public Assignment scheduleAssignment(Long assignmentId, LocalDateTime scheduledPublishAt, User lecturer) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));

        LocalDateTime now = deadlineService.now();
        if (scheduledPublishAt == null || scheduledPublishAt.isBefore(now)) {
            throw new AssignmentValidationException("Scheduled publication date must be in the future.");
        }

        if (assignment.getDueAt() != null && scheduledPublishAt.isAfter(assignment.getDueAt())) {
            throw new AssignmentValidationException("Scheduled publication date cannot exceed the submission deadline.");
        }

        assignment.setStatus(AssignmentStatus.SCHEDULED);
        assignment.setOpeningAt(scheduledPublishAt);

        Assignment updated = assignmentRepository.save(assignment);

        auditLogRepository.save(new AcademicAuditLog(
                lecturer != null ? lecturer.getUsername() : "SYSTEM",
                "ASSIGNMENT_SCHEDULED",
                "Assignment",
                updated.getId(),
                "Scheduled assignment '" + updated.getTitle() + "' for publication at " + scheduledPublishAt,
                "127.0.0.1"
        ));

        return updated;
    }

    public Assignment closeAssignment(Long assignmentId, User closedBy) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));

        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            throw new AssignmentValidationException("Only published assignments can be closed. Current status: " + assignment.getStatus());
        }

        LocalDateTime now = deadlineService.now();
        assignment.setStatus(AssignmentStatus.CLOSED);
        if (assignment.getClosingAt() == null || assignment.getClosingAt().isAfter(now)) {
            assignment.setClosingAt(now);
        }

        Assignment updated = assignmentRepository.save(assignment);

        auditLogRepository.save(new AcademicAuditLog(
                closedBy != null ? closedBy.getUsername() : "SYSTEM",
                "ASSIGNMENT_CLOSED",
                "Assignment",
                updated.getId(),
                "Closed submissions for assignment '" + updated.getTitle() + "'",
                "127.0.0.1"
        ));

        return updated;
    }

    public Assignment archiveAssignment(Long assignmentId, User archivedBy) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));

        assignment.setStatus(AssignmentStatus.ARCHIVED);
        Assignment updated = assignmentRepository.save(assignment);

        auditLogRepository.save(new AcademicAuditLog(
                archivedBy != null ? archivedBy.getUsername() : "SYSTEM",
                "ASSIGNMENT_ARCHIVED",
                "Assignment",
                updated.getId(),
                "Archived assignment '" + updated.getTitle() + "'",
                "127.0.0.1"
        ));

        return updated;
    }

    public Assignment cancelAssignment(Long assignmentId, User cancelledBy) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));

        if (assignment.getStatus() == AssignmentStatus.ARCHIVED) {
            throw new AssignmentValidationException("Cannot cancel an archived assignment.");
        }

        assignment.setStatus(AssignmentStatus.CANCELLED);
        Assignment updated = assignmentRepository.save(assignment);

        auditLogRepository.save(new AcademicAuditLog(
                cancelledBy != null ? cancelledBy.getUsername() : "SYSTEM",
                "ASSIGNMENT_CANCELLED",
                "Assignment",
                updated.getId(),
                "Cancelled assignment '" + updated.getTitle() + "'",
                "127.0.0.1"
        ));

        try {
            notificationService.notifyAssignmentCancelled(updated);
        } catch (Exception e) {
            log.warn("Failed to send cancellation notification: {}", e.getMessage());
        }

        return updated;
    }

    public int processScheduledAssignments() {
        LocalDateTime now = deadlineService.now();
        List<Assignment> readyToPublish = assignmentRepository.findScheduledAssignmentsReadyToPublish(now);
        int count = 0;
        for (Assignment a : readyToPublish) {
            try {
                publishAssignment(a.getId(), a.getCreatedBy());
                count++;
            } catch (Exception e) {
                log.error("Failed to auto-publish scheduled assignment ID {}: {}", a.getId(), e.getMessage());
            }
        }
        if (count > 0) {
            log.info("Auto-published {} scheduled assignments.", count);
        }
        return count;
    }
}

