package com.itsm.itsmbeleg.service;

import com.itsm.itsmbeleg.client.ServiceNowClient;
import com.itsm.itsmbeleg.dto.IncidentDto;
import org.springframework.stereotype.Service;

@Service
public class IncidentService {

    private final ServiceNowClient client;

    public IncidentService(ServiceNowClient client) {
        this.client = client;
    }

    public IncidentDto getIncidentByNumber(String number) {
        return client.getIncidentByNumber(number);
    }
}