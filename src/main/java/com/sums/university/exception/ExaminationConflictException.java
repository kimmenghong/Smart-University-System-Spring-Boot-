package com.sums.university.exception;

import com.sums.university.dto.examination.ExaminationConflictDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExaminationConflictException extends RuntimeException {

    private final List<ExaminationConflictDTO> conflicts;

    public ExaminationConflictException(String message) {
        super(message);
        this.conflicts = Collections.emptyList();
    }

    public ExaminationConflictException(String message, List<ExaminationConflictDTO> conflicts) {
        super(message);
        this.conflicts = (conflicts != null) ? new ArrayList<>(conflicts) : Collections.emptyList();
    }

    public List<ExaminationConflictDTO> getConflicts() {
        return conflicts;
    }

    public boolean hasConflicts() {
        return !conflicts.isEmpty();
    }
}
