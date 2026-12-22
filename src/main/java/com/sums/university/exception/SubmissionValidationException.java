package com.sums.university.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SubmissionValidationException extends RuntimeException {
    public SubmissionValidationException(String message) {
        super(message);
    }
}

