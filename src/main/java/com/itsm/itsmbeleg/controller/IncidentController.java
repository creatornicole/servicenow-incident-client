package com.itsm.itsmbeleg.controller;

import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.dto.IncidentResponseDto;
import com.itsm.itsmbeleg.dto.IncidentRequestDto;
import com.itsm.itsmbeleg.exception.IncidentNotFoundException;
import com.itsm.itsmbeleg.service.IncidentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;


import org.apache.coyote.Response;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service){
        this.service = service;
    }

    @GetMapping
    public List<IncidentDto> getIncidents(
            @RequestParam(required = false) String number,
            @RequestParam(required = false) String state,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(defaultValue = "false")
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

    @PostMapping("/cincident")
    public IncidentResponseDto createIncident(@RequestBody IncidentRequestDto incidentDto) {
        return service.createIncident(incidentDto);
    }


    @PatchMapping("/incidents")
    public IncidentResponseDto updateIncident(@RequestParam("number") String number,
                                                 @RequestBody IncidentRequestDto incidentDto) {
        return service.updateIncident(number, incidentDto);
    }

    @DeleteMapping
    public ResponseEntity<String> deleteIncidentByNumber(@RequestParam("number") String number) {
        boolean deleted = service.deleteIncidentByNumber(number);

        if (deleted) {
            return ResponseEntity.ok("Success: Incident " + number + " deleted successfully");
        }

        // exception will not be thrown here anymore, as it is handled in the service
        // and caught by the GlobalExceptionHandler
        throw new IncidentNotFoundException(number);
    }
}