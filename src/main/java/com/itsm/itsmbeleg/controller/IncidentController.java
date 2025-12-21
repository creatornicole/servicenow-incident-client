package com.itsm.itsmbeleg.controller;

import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.dto.IncidentResponseDto;
import com.itsm.itsmbeleg.dto.IncidentRequestDto;
import com.itsm.itsmbeleg.service.IncidentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
            @RequestParam(name="number", required = false) String number,
            @RequestParam(name="state", required = false) String state,
            @RequestParam(name="from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(name="to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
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
        return service.createIncident(incidentDto);
    }

    @PatchMapping
    public IncidentResponseDto updateIncident(@RequestParam(name="number") String number,
                                              @RequestBody IncidentRequestDto incidentDto) {
        return service.updateIncident(number, incidentDto);
    }

    @DeleteMapping
    public ResponseEntity<String> deleteIncidentByNumber(@RequestParam(name="number") String number) {
        boolean deleted = service.deleteIncidentByNumber(number);

        return deleted
                ? ResponseEntity.ok("Success: Incident " + number + " deleted successfully")
                : ResponseEntity.status(404).body("Incident " + number + " not found" );
    }
}
