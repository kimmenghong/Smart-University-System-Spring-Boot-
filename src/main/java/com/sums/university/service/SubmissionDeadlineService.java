package com.sums.university.service;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentExtension;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.exception.SubmissionDeadlineException;
import com.sums.university.repository.AssignmentExtensionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SubmissionDeadlineService {

    public static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");

    private final Clock clock;
    private final AssignmentExtensionRepository extensionRepository;

    public SubmissionDeadlineService() {
        this(Clock.system(UNIVERSITY_ZONE), null);
    }

    @Autowired
    public SubmissionDeadlineService(AssignmentExtensionRepository extensionRepository) {
        this(Clock.system(UNIVERSITY_ZONE), extensionRepository);
    }

    public SubmissionDeadlineService(Clock clock, AssignmentExtensionRepository extensionRepository) {
        this.clock = clock != null ? clock : Clock.system(UNIVERSITY_ZONE);
        this.extensionRepository = extensionRepository;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(this.clock.withZone(UNIVERSITY_ZONE));
    }

    /**
     * Resolves the effective due date, taking into account any approved individual student extension.
     */
    public LocalDateTime resolveEffectiveDueAt(Assignment assignment, Long studentId) {
        if (assignment == null) return null;
        if (studentId != null && extensionRepository != null) {
            Optional<AssignmentExtension> ext = extensionRepository.findByAssignmentIdAndStudentId(assignment.getId(), studentId);
            if (ext.isPresent() && ext.get().getExtendedDueAt() != null) {
                return ext.get().getExtendedDueAt();
            }
        }
        return assignment.getDueAt();
    }

    /**
     * Resolves the effective closing date, taking into account any approved extension.
     */
    public LocalDateTime resolveEffectiveClosingAt(Assignment assignment, Long studentId) {
        if (assignment == null) return null;
        if (studentId != null && extensionRepository != null) {
            Optional<AssignmentExtension> ext = extensionRepository.findByAssignmentIdAndStudentId(assignment.getId(), studentId);
            if (ext.isPresent() && ext.get().getExtendedClosingAt() != null) {
                return ext.get().getExtendedClosingAt();
            }
        }
        return assignment.getClosingAt();
    }

    /**
     * Validates whether an assignment is accepting submissions from a student right now.
     * Throws SubmissionDeadlineException if outside the valid window.
     * Returns true if late, false if on-time.
     */
    public boolean validateSubmissionWindow(Assignment assignment, Long studentId) {
        if (assignment == null) {
            throw new SubmissionDeadlineException("Assignment cannot be null.");
        }

        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            throw new SubmissionDeadlineException("Assignment is not open for submission (status: " + assignment.getStatus() + ").");
        }

        LocalDateTime current = now();

        // 1. Opening date check
        if (assignment.getOpeningAt() != null && current.isBefore(assignment.getOpeningAt())) {
            throw new SubmissionDeadlineException("Submissions have not opened yet. Opens at: " + assignment.getOpeningAt());
        }

        LocalDateTime effectiveDue = resolveEffectiveDueAt(assignment, studentId);
        LocalDateTime effectiveClosing = resolveEffectiveClosingAt(assignment, studentId);

        // 2. Closing date check
        if (effectiveClosing != null && current.isAfter(effectiveClosing)) {
            throw new SubmissionDeadlineException("Submission deadline has passed. Submissions closed at: " + effectiveClosing);
        }

        // 3. Late submission policy check
        boolean isLate = effectiveDue != null && current.isAfter(effectiveDue);
        if (isLate && !assignment.isAllowLateSubmission() && effectiveClosing == null) {
            throw new SubmissionDeadlineException("Late submissions are not permitted for this assignment.");
        }

        return isLate;
    }

    public Clock getClock() {
        return clock;
    }
}

