package com.itsm.itsmbeleg.controller;

import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.service.IncidentService;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service){
        this.service = service;
    }

    @GetMapping("/incidents/{number}")
    public IncidentDto getIncident(@PathVariable String number) {
        return service.getIncidentByNumber(number);
    }

    @GetMapping("incidents/recent")
    public List<IncidentDto> getRecentIncidents() {
        return service.getRecentIncidents();
    }

    @GetMapping("/incidents/{state}")
    public List<IncidentDto> getIncidentsByState(@PathVariable String state) {
        return service.getIncidentsByState(state);
    }

    @DeleteMapping("/incidents")
    public ResponseEntity<String> deleteIncidentByNumber(@RequestParam("number") String number) {
        boolean deleted = service.deleteIncidentByNumber(number);

        return deleted
                ? ResponseEntity.ok("Success: Incident " + number + " deleted successfully")
                : ResponseEntity.status(404).body("Incident " + number + " not found" );
    }
}
