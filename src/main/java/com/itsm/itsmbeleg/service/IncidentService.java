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

    public IncidentDto getIncidentByNumber(String number) {
        return client.getIncidentByNumber(number);
    }

    public List<IncidentDto> getRecentIncidents() {
        // Requirement: get incidents from the previous day up to the current time
        LocalDateTime nowDateTime = LocalDateTime.now();
        LocalDateTime yesterdayDateTime = LocalDate.now().minusDays(1).atStartOfDay();

        // convert to strings for correct format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String now = nowDateTime.format(formatter);             // current time
        String yesterday = yesterdayDateTime.format(formatter); // yesterday 00:00:00

        return client.getRecentIncidents(yesterday, now);
    }

    public List<IncidentDto> getIncidentsByState(String state) {
        // convert state name into ServiceNow ID
        int stateId = IncidentState.toId(state);
        return client.getIncidentsByState(stateId);
    }

    public boolean deleteIncidentByNumber(String number) {
        // ServiceNow API can only delete incidents by sys_id, not by incident number, so we must get it first
        String sysId = client.getSysIdByIncidentNumber(number);
        return client.deleteIncidentBySysId(sysId);
    }
}