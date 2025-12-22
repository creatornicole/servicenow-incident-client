package com.itsm.itsmbeleg.dto.incident;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object (DTO) for creating and updating a ServiceNow incident.
 * <p>
 * This class contains only the fields that the client is allowed to set, enabling easy JSON to Java conversion and
 * vice versa (@JsonProperty), while keeping application layers decoupled and maintainable.
 */
public class IncidentRequestDto {

    /**
     * Short description of the incident (mandatory for creation)
     * Maps the JSON property "short_description" to this Java field
     */
    @JsonProperty("short_description")
    private String shortDescription;

    /**
     * Detailed description of the incident
     * Maps the JSON property "description" to this Java field
     */
    @JsonProperty("description")
    private String description;

    // ===== Getters and Setters =====

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
