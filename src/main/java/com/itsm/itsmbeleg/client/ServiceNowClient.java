package com.itsm.itsmbeleg.client;

import com.itsm.itsmbeleg.dto.IncidentDto;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Client for communicating with the ServiceNow REST API.
 * <p>
 * Encapsulates all HTTP calls to ServiceNOW (GET, POST, PUT, DELETE), handles authentication, builds URLs with
 * query parameters for specific incidents, and maps JSON responses to Java objects (IncidentDto).
 */
@Component
public class ServiceNowClient {

    private final RestTemplate restTemplate;
    private final String username;
    private final String password;
    private final String incidentUrl;

    /**
     * Constructs a ServiceNowClient and initializes connection parameters.
     * <p>
     * Loads environment variables from a .env file using Dotenv to obtain the ServiceNow instance, username, and
     * password. Initializes the RestTemplate for making HTTP requests.
     */
    public ServiceNowClient() {
        Dotenv dotenv = Dotenv.load();

        String instanceUrl = "https://" + dotenv.get("SERVICENOW_INSTANCE") + ".service-now.com";
        this.username = dotenv.get("SERVICENOW_USER");
        this.password = dotenv.get("SERVICENOW_PASSWORD");
        this.incidentUrl = instanceUrl + "/api/now/v1/table/incident";

        this.restTemplate = new RestTemplate();
    }

    /**
     * Retrieves an incident from ServiceNow by its unique incident number.
     *
     * @param number unique incident number (e.g., "INC0012345")
     * @return corresponding IncidentDto if found; {@code null} if not found.
     */
    public IncidentDto getIncidentByNumber(String number) {
        // build url with query parameter incident number
        String query = "number=" + number;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowResponse response = executeGetRequest(url);

        // return the first incident if available, otherwise null
        return response != null && response.getResult() != null
                ? response.getResult()[0]
                : null;
    }

    /**
     * Retrieves a list of incidents from ServiceNow that were created within the specified time range.
     *
     * @param start start timestamp (inclusive) in the format "yyyy-MM-dd HH:mm:ss"
     * @param end end timestamp (inclusive) in the format "yyyy-MM-dd HH:mm:ss"
     * @return a {@link List} of {@link IncidentDto} objects representing the incidents found;
     *          returns an empty list if no incidents match the query.
     */
    public List<IncidentDto> getRecentIncidents(String start, String end) {
        // https://www.ikconsulting.com/post/understanding-the-difference-between-created-and-opened-fields-in-servicenow
        String query = "sys_created_on>=" + start + "^sys_created_on<=" + end;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowResponse response = executeGetRequest(url);

        return response != null && response.getResult() != null
                ? Arrays.asList(response.getResult())
                : Collections.emptyList(); // no incidents found, return empty list
    }

    /**
     * Retrieves a list of incidents from ServiceNow filtered by their state.
     *
     * @param stateId numeric ID representing the incident state
     * @return list of IncidentDto objects matching the given state;
     *          an empty list if no incidents are found.
     */
    public List<IncidentDto> getIncidentsByState(int stateId) {
        String query = "state=" + stateId;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowResponse response = executeGetRequest(url);

        return response != null && response.getResult() != null
                ? Arrays.asList(response.getResult())
                : Collections.emptyList(); // no incidents found, return empty list
    }

    /**
     * Executes a GET request to the given ServiceNow API URL.
     *
     * @param url full URL including any query parameters.
     * @return a {@link ServiceNowResponse} containing the results returned by the API.
     */
    private ServiceNowResponse executeGetRequest(String url) {
        HttpHeaders headers = createHeaders();

        // Http entity with headers - no body needed for GET
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // execute the API request and map JSON to ServiceNowResponse
        ResponseEntity<ServiceNowResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                ServiceNowResponse.class
        );

        return response.getBody();
    }

    /**
     * Creates HTTP headers for ServiceNow requests.
     * <p>
     * Sets the expected response format to JSON and includes Basic Authentication using the username and password.
     *
     * @return HttpHeaders with authentication and content-type configuration.
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json"); // expect JSON response

        // set up basic auth header (Base64 encoded)
        String auth = username + ":" + password;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encodedAuth);

        return headers;
    }

    /**
     * Internal wrapper class for mapping ServiceNow API JSON responses.
     * <p>
     * The ServiceNow REST API returns a JSON object with a "result" array containing incidents. This class provides
     * easy access to the incidents as {@link IncidentDto} objects, with automatic mapping from the JSON response.
     */
    private static class ServiceNowResponse {
        private IncidentDto[] result;

        /**
         * Returns the array of incidents from the ServiceNow REST API response as {@link IncidentDto} objects
         *
         * @return array of {@link IncidentDto} objects.
         */
        public IncidentDto[] getResult() { return result; }

        /**
         * Sets the array of incidents for the API response.
         * -----
         * Note: This setter is called automatically when the JSON response from the ServiceNow API is converted into
         * this object. It is not called manually.
         *
         * @param value array of {@link IncidentDto} objects.
         */
        public void setResult(IncidentDto[] value) { this.result = value; }
    }
}