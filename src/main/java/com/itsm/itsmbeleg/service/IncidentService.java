package com.itsm.itsmbeleg.service;

import com.itsm.itsmbeleg.client.ServiceNowClient;
import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.model.IncidentState;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class IncidentService {

    private final ServiceNowClient client;

    public IncidentService(ServiceNowClient client) {
        this.client = client;
    }

    // return List<IncidentDto> since more than one incident can have the given number
    public List<IncidentDto> getIncidentByNumber(String number) {
        return client.getIncidentByNumber(number);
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
        // TODO: implement "Liste aller Incidents"
        return null; // placeholder
    }

    public boolean deleteIncidentByNumber(String number) {
        // ServiceNow API can only delete incidents by sys_id, not by incident number, so we must get it first
        String sysId = client.getSysIdByIncidentNumber(number);
        return client.deleteIncidentBySysId(sysId);
    }
}