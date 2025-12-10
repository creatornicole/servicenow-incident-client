package com.itsm.itsmbeleg.controller;

import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.service.IncidentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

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



}
