package com.itsm.itsmbeleg.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.itsm.itsmbeleg.dto.incident.IncidentRequestDto;
import com.itsm.itsmbeleg.dto.incident.IncidentResponseDto;
import com.itsm.itsmbeleg.service.IncidentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.exceptions.verification.WantedButNotInvoked;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link IncidentController}
 *
 * <p>
 *     This test class verifies the behavior of the IncidentController's methods under different
 *     input scenarios using mocked dependencies (IncidentService).
 * </p>
 * <p>
 *     Testing conventions followed in this class:
 * </p>
 * <ul>
 *     <li>AAA Pattern: Arrange (setup test scenario), Act (call method under test), Assert (verify result)</li>
 *     <li>Test naming convention: {@code methodName_StateUnderTest_ExpectedBehavior()} for clarity and readability</li>
 *     <li>Mockito is used to mock dependencies and capture method arguments</li>
 * </ul>
 *
 * <p>
 *     References:
 *     <a href="https://medium.com/@smita.s.kothari/unit-testing-in-spring-boot-best-practices-with-sample-code-e483eaa4cc19">
 *         Unit Testing in Spring Boot: Best Practices with Sample Code
 *     </a>
 * </p>
 */

@ExtendWith(MockitoExtension.class)
class IncidentControllerTest {

    @Mock
    private IncidentService incidentService;
    @InjectMocks
    private IncidentController incidentController;

    @Test
    void getIncidents_noParams_callsGetAllIncidents() {
        incidentController.getIncidents(null, null, null, null, false);

        verify(incidentService).getAllIncidents();
        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void getIncidents_withState_callsGetIncidentsByState() {
        String state = "new";

        incidentController.getIncidents(null, state, null, null, false);

        verify(incidentService).getIncidentsByState(state);
        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void getIncidents_dateRangeTrueAndNoFromTo_usesDefaults_callsIncidentsByDateRange() {
        boolean dateRange = true;
        // capture the current time to validate that the computed 'end' is 'now' or later
        LocalDateTime beforeCall = LocalDateTime.now();

        incidentController.getIncidents(null, null, null, null, dateRange);

        // ArgumentCaptor allows to inspect what values the controller passed to the service
        ArgumentCaptor<LocalDateTime> startCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> endCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

        // verify the controller calls getIncidentByDateRange and capture the arguments
        verify(incidentService).getIncidentsByDateRange(startCaptor.capture(), endCaptor.capture());

        // extract the captured start and end dates
        LocalDateTime start = startCaptor.getValue();
        LocalDateTime end = endCaptor.getValue();

        // define expected default start: yesterday at 00:00
        LocalDateTime expectedStart = LocalDate.now().minusDays(1).atStartOfDay();

        // verify that the controller computed the correct default start date
        assertEquals(expectedStart, start, "Default start should be yesterday 00:00");

        // verify that the controller computed the correct default end date (now or later)
        assertTrue(end.isAfter(beforeCall) || end.isEqual(beforeCall),
                "Default end should be now or later");

        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void getIncidents_numberAndState_numberHasPriority_callsIncidentByNumber() {
        String number = "INC0012345";
        String state = "new";

        incidentController.getIncidents(number, state, null, null, false);

        verify(incidentService).getIncidentByNumber(number);
        verify(incidentService, never()).getIncidentsByState(anyString());
        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void createIncident_nullInput_throwsException() {
        assertThrows(NullPointerException.class, () -> incidentController.createIncident(null));
        verifyNoInteractions(incidentService);
    }

    @Test
    void createIncident_validInput_callsService() {
        IncidentRequestDto dto  = new IncidentRequestDto();
        dto.setDescription("Test ShortDescription");
        dto.setShortDescription("Test Description");

        incidentController.createIncident(dto);

        verify(incidentService).createIncident(dto);
        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void updateIncident_nullInput_doesNotCallService() {
        incidentController.updateIncident(null, null);
        verifyNoInteractions(incidentService);
    }

    @Test
    void updateIncident_validInput_callsService() {
        String number = "INC9912345";
        IncidentRequestDto dto  = new IncidentRequestDto();
        dto.setShortDescription("Test ShortDescription");

        incidentController.updateIncident(number, dto);

        verify(incidentService).updateIncident(number, dto);
        verifyNoMoreInteractions(incidentService);
    }
}
