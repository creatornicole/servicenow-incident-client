package com.itsm.itsmbeleg.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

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
}
