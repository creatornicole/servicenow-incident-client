package com.itsm.itsmbeleg.service;

import com.itsm.itsmbeleg.exception.ErrorResponse;
import com.itsm.itsmbeleg.exception.ValidationException;
import com.itsm.itsmbeleg.model.IncidentState;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * ValidationService class is responsible for validating the input data. It performs checks such as validating the
 * format of the incident number. If validation fails, it throws a ValidationException with a relevant error message.
 */
@Service
public class ValidationService {

    public void validateIncidentNumber(String incidentNumber){
        if (incidentNumber == null || !Pattern.matches("^INC\\d{7}$", incidentNumber)) {
            throw new ValidationException(new ErrorResponse(
                    "INVALID_INCIDENT_NUMBER",
                    "Invalid incident number format. It must start with 'INC' followed by exactly 7 digits."
            ));
        }
    }

    public void validateStateName(String state){
        if (!IncidentState.isValid(state)) {
            String validStates = IncidentState.getValidStatesAsString();
            throw new ValidationException(new ErrorResponse(
                    "INVALID_INCIDENT_STATE",
                    String.format("Invalid incident state: '%s'. Valid states are: %s.", state, validStates)
            ));
        }
    }

    public void validateDateRange(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException(new ErrorResponse(
                    "INVALID_DATE_RANGE",
                    "The 'from' date cannot be after the 'to' date."
            ));
        }

        if (from != null && from.isAfter(LocalDateTime.now())) {
            throw new ValidationException(new ErrorResponse(
                    "INVALID_DATE",
                    "The 'from' date cannot be in the future."
            ));
        }
    }

}
