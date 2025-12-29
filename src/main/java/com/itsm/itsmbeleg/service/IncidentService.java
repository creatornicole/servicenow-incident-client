package com.itsm.itsmbeleg.service;

import com.itsm.itsmbeleg.client.ServiceNowClient;
import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.dto.IncidentResponseDto;
import com.itsm.itsmbeleg.dto.IncidentRequestDto;
import com.itsm.itsmbeleg.model.IncidentState;
import com.itsm.itsmbeleg.exception.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class IncidentService {

    private final ServiceNowClient client;
    private final ValidationService validationService;

    @Autowired
    public IncidentService(ServiceNowClient client, ValidationService validationService) {
        this.client = client;
        this.validationService = validationService;
    }

    // return List<IncidentDto> since more than one incident can have the given number
    public List<IncidentDto> getIncidentByNumber(String number) {
        validationService.validateIncidentNumber(number);
        return client.getIncidentByNumber(number);
    }

    public IncidentResponseDto createIncident(IncidentRequestDto dto) { return  client.createIncident(dto);
    }

    public IncidentResponseDto updateIncident(String number, IncidentRequestDto incidentDto) {
        // ServiceNow API can only update incidents by sys_id, not by incident number, so we must get it first
        String sysID = client.getSysIdByIncidentNumber(number);
        return client.updateIncident(sysID, incidentDto);
    }

    public List<IncidentDto> getIncidentsByDateRange(LocalDateTime start, LocalDateTime end) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String start_str = start.format(formatter);
        String end_str = end.format(formatter);
        return client.getIncidentsByDateRange(start_str, end_str);
    }

    public List<IncidentDto> getIncidentsByState(String state) {
        // check if given state exists
        if (!IncidentState.isValid(state)) {
            // state not valid -> throw exception
            throw new IllegalArgumentException("Invalid state: " + state);
        }
        // convert state name into ServiceNow ID
        int stateId = IncidentState.toId(state);

        return client.getIncidentsByState(stateId);
    }

    public List<IncidentDto> getAllIncidents() {
        return client.getAllIncidents();
    }

    public boolean deleteIncidentByNumber(String number) {
        // ServiceNow API can only delete incidents by sys_id, not by incident number, so we must get it first
        String sysId = client.getSysIdByIncidentNumber(number);
        return client.deleteIncidentBySysId(sysId);
    }
}