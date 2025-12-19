package com.itsm.itsmbeleg.client;

import com.itsm.itsmbeleg.dto.IncidentResponseDto;

/**
 * Wrapper class for mapping ServiceNow API JSON responses that return multiple incidents.
 * <p>
 * The ServiceNow REST API returns a JSON object with a "result" array containing incidents. This class provides
 * easy access to the incidents as {@link IncidentResponseDto} objects, with automatic mapping from the JSON response.
 */
public class ServiceNowListResponse {

    private IncidentResponseDto[] result;

    /**
     * Returns the array of incidents from the ServiceNow REST API response as {@link IncidentResponseDto} objects
     *
     * @return array of {@link IncidentResponseDto} objects.
     */
    public IncidentResponseDto[] getResult() { return result; }

    /**
     * Sets the array of incidents for the API response.
     * <p>
     * Note: This setter is called automatically when the JSON response from the ServiceNow API is converted into
     * this object. It is and should not be called manually in client code.
     *
     * @param value array of {@link IncidentResponseDto} objects.
     */
    public void setResult(IncidentResponseDto[] value) { this.result = value; }
}

