package com.itsm.itsmbeleg.exception;


import com.itsm.itsmbeleg.service.IncidentService;

/**
 * Custom exception that is thrown when an incident cannot be found.
 * The exception carries a simple error message.
 */
public class IncidentNotFoundException extends RuntimeException {

    public IncidentNotFoundException(String incidentNumber) {
        super("Incident with number " + incidentNumber + " not found.");
    }
}
