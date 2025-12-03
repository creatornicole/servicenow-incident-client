package com.itsm.itsmbeleg.client;

import com.itsm.itsmbeleg.dto.IncidentDto;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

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


        // String url = incidentUrl + "?sysparm_query=number" + URLEncoder.encode("=" + number, StandardCharsets.UTF_8);
        String url = incidentUrl + "?sysparm_query=number=" + number;

        ServiceNowResponse response = executeGetRequest(url);

        // check if any results were returned
        if (response != null && response.getResult().length > 0) {
            return response.getResult()[0];
        }
        // incident not found, return null
        return null;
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