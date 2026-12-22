package com.sums.university.service;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentDeadlineState;
import com.sums.university.entity.AssignmentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class AssignmentDeadlineService {

    public static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");
    public static final long DEFAULT_DUE_SOON_HOURS = 48L; // 48 hours threshold

    private final Clock clock;
    private final long dueSoonHours;

    @Autowired
    public AssignmentDeadlineService() {
        this(Clock.system(UNIVERSITY_ZONE), DEFAULT_DUE_SOON_HOURS);
    }

    public AssignmentDeadlineService(Clock clock) {
        this(clock, DEFAULT_DUE_SOON_HOURS);
    }

    public AssignmentDeadlineService(Clock clock, long dueSoonHours) {
        this.clock = clock != null ? clock : Clock.system(UNIVERSITY_ZONE);
        this.dueSoonHours = dueSoonHours > 0 ? dueSoonHours : DEFAULT_DUE_SOON_HOURS;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(this.clock.withZone(UNIVERSITY_ZONE));
    }

    public AssignmentDeadlineState calculateDeadlineState(Assignment assignment) {
        return calculateDeadlineState(assignment, now());
    }

    public AssignmentDeadlineState calculateDeadlineState(Assignment assignment, LocalDateTime currentDateTime) {
        if (assignment == null) {
            return AssignmentDeadlineState.CLOSED;
        }

        LocalDateTime now = currentDateTime != null ? currentDateTime : now();

        if (assignment.getStatus() == AssignmentStatus.CLOSED
                || assignment.getStatus() == AssignmentStatus.CANCELLED
                || assignment.getStatus() == AssignmentStatus.ARCHIVED) {
            return AssignmentDeadlineState.CLOSED;
        }

        // Check if not yet open
        if (assignment.getOpeningAt() != null && now.isBefore(assignment.getOpeningAt())) {
            return AssignmentDeadlineState.NOT_OPEN;
        }

        // Check hard closing cutoff
        if (assignment.getClosingAt() != null && now.isAfter(assignment.getClosingAt())) {
            return AssignmentDeadlineState.CLOSED;
        }

        // Check due date
        LocalDateTime dueAt = assignment.getDueAt();
        if (dueAt != null) {
            if (now.isAfter(dueAt)) {
                // Past deadline
                if (assignment.getAllowLateSubmission()) {
                    // Late submission allowed and before closing cutoff
                    if (assignment.getClosingAt() == null || now.isBefore(assignment.getClosingAt())) {
                        return AssignmentDeadlineState.OVERDUE;
                    }
                }
                return AssignmentDeadlineState.CLOSED;
            }

            // Before deadline: check if due soon
            if (now.plusHours(this.dueSoonHours).isAfter(dueAt)) {
                return AssignmentDeadlineState.DUE_SOON;
            }
        }

        return AssignmentDeadlineState.OPEN;
    }

    public boolean canSubmit(Assignment assignment) {
        return canSubmit(assignment, now());
    }

    public boolean canSubmit(Assignment assignment, LocalDateTime currentDateTime) {
        if (assignment == null) {
            return false;
        }
        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            return false;
        }

        LocalDateTime now = currentDateTime != null ? currentDateTime : now();

        if (assignment.getOpeningAt() != null && now.isBefore(assignment.getOpeningAt())) {
            return false;
        }

        if (assignment.getClosingAt() != null && now.isAfter(assignment.getClosingAt())) {
            return false;
        }

        LocalDateTime dueAt = assignment.getDueAt();
        if (dueAt != null && now.isAfter(dueAt)) {
            return assignment.getAllowLateSubmission() != null && assignment.getAllowLateSubmission();
        }

        return true;
    }

    public long getDueSoonHours() {
        return dueSoonHours;
    }
}

