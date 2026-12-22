package com.sums.university.exception;

public class ExaminationNotFoundException extends RuntimeException {

    public ExaminationNotFoundException(String message) {
        super(message);
    }

    public ExaminationNotFoundException(Long id) {
        super("Examination schedule not found with ID: " + id);
    }
}
