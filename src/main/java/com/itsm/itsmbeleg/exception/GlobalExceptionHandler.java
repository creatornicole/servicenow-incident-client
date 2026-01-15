package com.itsm.itsmbeleg.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

/**
 * Global exception handler that handles ValidationException thrown by the ValidationService class. It returns a
 * ReponseEntity with HTTP Status 400 (Bad Request) and the associated error message.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex) {
        ErrorResponse errorResponse = ex.getErrorResponse();

        // return HTTP Status 400 (Bad Request) including the error message
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        // handle the mismatch exception and return a meaningful error response
        String errorMessage = "Invalid format for parameter: " + ex.getName();

        if (ex.getRequiredType() == LocalDateTime.class) {
            errorMessage = "Invalid date format. Expected format: yyyy-MM-ddTHH:mm:ss";
        }

        // create the error response
        ErrorResponse errorResponse = new ErrorResponse(
                "INVALID_PARAMETER_FORMAT",
                errorMessage
        );

        // return HTTP Status 400 (Bad Request) with the custom error message
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(IncidentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleIncidentNotFoundException(IncidentNotFoundException ex) {
        String errorMessage = ex.getMessage();

        ErrorResponse errorResponse = new ErrorResponse(
                "INCIDENT_NOT_FOUND",
                errorMessage
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
}
