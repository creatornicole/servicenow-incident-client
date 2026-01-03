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
 *     This test class verifies the behavior of the IncidentController's {@code getIncidents} method under different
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

    /**
     * Test case 1: No request parameters provided
     * Expected behavior: Calls getAllIncidents()
     */
    @Test
    void getIncidents_noParams_callsGetAllIncidents() {
        // Act (call the method under test)
        incidentController.getIncidents(null, null, null, null, false);

        // Assert (verify the result)
        verify(incidentService).getAllIncidents();
        verifyNoMoreInteractions(incidentService);
    }

    /**
     * Test case 2: Only state parameter provided
     * Expected behavior: Calls getIncidentsByState() with the given state
     */
    @Test
    void getIncidents_withState_callsGetIncidentsByState() {
        String state = "new";

        // Act (call the method under test)
        incidentController.getIncidents(null, state, null, null, false);

        // Assert (verify the result)
        verify(incidentService).getIncidentsByState(state);
        verifyNoMoreInteractions(incidentService);
    }

    /**
     * Test case 3: dateRange flag true, no from/to provided
     * Expected behavior: Calls getIncidentsByDateRange() with default start (yesterday 00:00) and end (now)
     */
    @Test
    void getIncidents_dateRangeTrueAndNoFromTo_usesDefaults() {
        boolean dateRange = true;
        // capture the current time to validate that the computed 'end' is 'now' or later
        LocalDateTime beforeCall = LocalDateTime.now();

        // Act (call the method under test)
        incidentController.getIncidents(null, null, null, null, dateRange);

        // Assert (verify the result)
        // to capture the arguments passed to the service method
        ArgumentCaptor<LocalDateTime> startCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> endCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

        // verify that the controller calls the correct service method with the captured arguments
        verify(incidentService).getIncidentsByDateRange(startCaptor.capture(), endCaptor.capture());

        LocalDateTime start = startCaptor.getValue();
        LocalDateTime end = endCaptor.getValue();

        LocalDateTime expectedStart = LocalDate.now().minusDays(1).atStartOfDay();

        // verify default start: yesterday at 00:00
        assertEquals(expectedStart, start,
                "Default start should be yesterday 00:00");
        // verify default end: current time (or at least after beforeCall)
        assertTrue(end.isAfter(beforeCall) || end.isEqual(beforeCall),
                "Default end should be now or later");
        verifyNoMoreInteractions(incidentService);
    }

    /**
     * Test case 4: number + state provided
     * Expected behavior: number has priority -> calls getIncidentByNumber()
     */
    @Test
    void getIncidents_numberAndState_numberHasPriority() {
        String number = "INC0012345";
        String state = "new";

        // Act (call the method under test)
        incidentController.getIncidents(number, state, null, null, false);

        // Assert (verify the result)
        verify(incidentService).getIncidentByNumber(number);
        verify(incidentService, never()).getIncidentsByState(anyString());
        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void create_Incident_Happy_and_ExceptionPath_NullInput() {
        IncidentRequestDto dto  = new IncidentRequestDto();
        dto.setDescription("Test ShortDescription");
        dto.setShortDescription("Test Description");

        //ExceptionPath
        assertThrows(NullPointerException.class, () -> {
            incidentController.createIncident(null);
        });

        //HappyPath
        incidentController.createIncident(dto);
        verify(incidentService).createIncident(dto);
        verifyNoMoreInteractions(incidentService);
    }

    @Test
    void update_Incident_Happy_and_ExceptionPath_NullInput()
    {
        String number = "INC9912345";
        IncidentRequestDto dto  = new IncidentRequestDto();
        dto.setShortDescription("Test ShortDescription");

        //ExceptionPath Nullinput
        incidentController.updateIncident(null, null);
        verifyNoInteractions(incidentService);

        //HappyPath
        incidentController.updateIncident(number, dto);
        verify(incidentService).updateIncident(number, dto);
    }
}
