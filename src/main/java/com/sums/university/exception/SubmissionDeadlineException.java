package com.sums.university.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SubmissionDeadlineException extends RuntimeException {
    public SubmissionDeadlineException(String message) {
        super(message);
    }
}

