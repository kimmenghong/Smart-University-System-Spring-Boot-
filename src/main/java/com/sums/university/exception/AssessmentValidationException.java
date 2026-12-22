package com.sums.university.exception;

public class AssessmentValidationException extends RuntimeException {

    public AssessmentValidationException(String message) {
        super(message);
    }

    public AssessmentValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
