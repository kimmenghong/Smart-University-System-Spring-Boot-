package com.sums.university.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class AssignmentAccessDeniedException extends RuntimeException {
    public AssignmentAccessDeniedException(String message) {
        super(message);
    }
}

