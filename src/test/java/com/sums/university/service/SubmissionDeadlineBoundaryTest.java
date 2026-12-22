package com.sums.university.service;

import com.sums.university.entity.*;
import com.sums.university.exception.SubmissionDeadlineException;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class SubmissionDeadlineBoundaryTest {
    private final ZoneId zone = ZoneId.of("Asia/Phnom_Penh");
    private final LocalDateTime due = LocalDateTime.of(2026, 12, 12, 12, 0);
    private Assignment assignment() {
        Assignment a = new Assignment();
        a.setStatus(AssignmentStatus.PUBLISHED); a.setDueAt(due); a.setAllowLateSubmission(false);
        return a;
    }
    private SubmissionDeadlineService at(LocalDateTime time) {
        return new SubmissionDeadlineService(Clock.fixed(time.atZone(zone).toInstant(), zone), null);
    }
    @Test void exactDeadlineIsOnTimeButOneNanosecondLaterIsRejected() {
        Assignment a = assignment();
        assertThat(at(due).validateSubmissionWindow(a, 1L)).isFalse();
        assertThatThrownBy(() -> at(due.plusNanos(1)).validateSubmissionWindow(a, 1L)).isInstanceOf(SubmissionDeadlineException.class);
    }
    @Test void exactClosingIsAcceptedAndAfterClosingIsRejected() {
        Assignment a = assignment(); a.setAllowLateSubmission(true); a.setClosingAt(due.plusDays(1));
        assertThat(at(due.plusDays(1)).validateSubmissionWindow(a, 1L)).isTrue();
        assertThatThrownBy(() -> at(due.plusDays(1).plusNanos(1)).validateSubmissionWindow(a, 1L)).isInstanceOf(SubmissionDeadlineException.class);
    }
    @Test void draftAssignmentCannotReceiveFormalSubmission() {
        Assignment a = assignment(); a.setStatus(AssignmentStatus.DRAFT);
        assertThatThrownBy(() -> at(due.minusHours(1)).validateSubmissionWindow(a, 1L)).isInstanceOf(SubmissionDeadlineException.class);
    }
}
