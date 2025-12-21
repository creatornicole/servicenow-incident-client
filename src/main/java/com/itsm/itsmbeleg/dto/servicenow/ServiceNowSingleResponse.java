package com.itsm.itsmbeleg.dto.servicenow;

import com.itsm.itsmbeleg.dto.incident.IncidentResponseDto;

/**
 * Wrapper class for mapping ServiceNow API JSON responses that return a single incident.
 * <p>
 * When creating or updating an incident via ServiceNow REST API, the response contains a "result" field with a single
 * incident object. This class provides a typed wrapper for easy access to the incident as an
 * {@link IncidentResponseDto}.
 * <p>
 * <strong>Note:</strong>
 * INTERNAL DTO - do not expose outside the ServiceNow client.
 */
public class ServiceNowSingleResponse {

    private IncidentResponseDto result;

    /**
     * Returns the incident from the ServiceNow REST API response as {@link IncidentResponseDto} object
     *
     * @return {@link IncidentResponseDto} object representing the incident
     */
    public IncidentResponseDto getResult() { return result; }

    /**
     * Sets the incident for the API response.
     * <p>
     * Note: This setter is called automatically when the JSON response from the ServiceNow API is converted into
     * this object. It is and should not be called manually in client code.
     *
     * @param value array of {@link IncidentResponseDto} objects.
     */
    public void setResult(IncidentResponseDto value) { this.result = value; }
}
