package com.itsm.itsmbeleg.exception;

/**
 * Custom exception that extends RuntimeException. It is thrown when data validation fails in the ValidationService
 * class. It carries an ErrorResponse which contains details about the validation error.
 *
 */
public class ValidationException extends RuntimeException {
    private final ErrorResponse errorResponse;

    public ValidationException(ErrorResponse errorResponse) {
        super("Validation failed");
        this.errorResponse = errorResponse;
    }

    public ErrorResponse getErrorResponse() {
        return errorResponse;
    }
}
