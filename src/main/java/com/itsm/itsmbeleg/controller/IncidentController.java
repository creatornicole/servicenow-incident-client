package com.itsm.itsmbeleg.controller;

import com.itsm.itsmbeleg.dto.incident.IncidentResponseDto;
import com.itsm.itsmbeleg.dto.incident.IncidentRequestDto;
import com.itsm.itsmbeleg.exception.IncidentNotFoundException;
import com.itsm.itsmbeleg.service.IncidentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service){
        this.service = service;
    }

    @GetMapping
    public List<IncidentResponseDto> getIncidents(
            @RequestParam(name="number", required = false) String number,
            @RequestParam(name="state", required = false) String state,
            @RequestParam(name="from", required = false)
            // e.g.: /api/incidents?from=2025-07-23T13:00:00&to=2027-06-23T19:00:00
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) // yyyy-MM-ddTHH:mm:ss
            LocalDateTime from,
            @RequestParam(name="to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) // yyyy-MM-ddTHH:mm:ss
            LocalDateTime to,
            @RequestParam(name="dateRange", defaultValue = "false")
            boolean dateRange
    ) {
        if (number != null) {
            return service.getIncidentByNumber(number);
        }
        if (state != null) {
            return service.getIncidentsByState(state);
        }
        if (dateRange || from != null || to != null) {
            // Requirement: get incidents from the previous day up to the current time
            LocalDateTime start =
                    from != null ? from : LocalDate.now().minusDays(1).atStartOfDay();
            LocalDateTime end =
                    to != null ? to : LocalDateTime.now();

            return service.getIncidentsByDateRange(start, end);
        }
        return service.getAllIncidents();
    }

    @PostMapping
    public IncidentResponseDto createIncident(@RequestBody IncidentRequestDto incidentDto) {
        if (incidentDto.getShortDescription() != null || !Objects.equals(incidentDto.getShortDescription(), "")) {
            return service.createIncident(incidentDto);
        }
        return null;
    }


    @PatchMapping
    public IncidentResponseDto updateIncident(@RequestParam(name="number") String number,
                                                 @RequestBody IncidentRequestDto incidentDto) {
        if (number != null && incidentDto != null) {
            return service.updateIncident(number, incidentDto);
        }
        return null;
    }

    @DeleteMapping
    public ResponseEntity<String> deleteIncidentByNumber(@RequestParam(name="number") String number) {
        boolean deleted = service.deleteIncidentByNumber(number);

        if (deleted) {
            return ResponseEntity.ok("Success: Incident " + number + " deleted successfully");
        }

        // exception will not be thrown here anymore, as it is handled in the service
        // and caught by the GlobalExceptionHandler
        throw new IncidentNotFoundException(number);
    }
}