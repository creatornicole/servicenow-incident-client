package com.itsm.itsmbeleg.client;

import com.itsm.itsmbeleg.dto.IncidentDto;
import com.itsm.itsmbeleg.dto.IncidentResponseDto;
import com.itsm.itsmbeleg.dto.IncidentRequestDto;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.*;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
//import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
//import org.apache.hc.client5.http.impl.classic.HttpClients;


import java.io.IOException;
import java.util.*;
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
    //load .env file if not missing
    Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    //load variables depending on AzureVars or .env 
    String instanceName = System.getenv("SN_INSTANCE");
    if (instanceName == null) instanceName = dotenv.get("SERVICENOW_INSTANCE");

    this.username = (System.getenv("SN_USER") != null) ? System.getenv("SN_USER") : dotenv.get("SERVICENOW_USER");
    this.password = (System.getenv("SN_PASS") != null) ? System.getenv("SN_PASS") : dotenv.get("SERVICENOW_PASSWORD");

    String instanceUrl = "https://" + instanceName + ".service-now.com";
    this.incidentUrl = instanceUrl + "/api/now/v1/table/incident";

    // use PATCH-capable HTTP client
    CloseableHttpClient httpClient = HttpClients.createDefault();
    HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
    this.restTemplate = new RestTemplate(requestFactory);

    restTemplate.setErrorHandler(new CustomResponseErrorHandler());
    }

    /**
     * Retrieves all incidents that the authenticated ServiceNow user is allowed to see.
     * <p>
     * The incidents are fetched via the ServiceNow REST API, which automatically enforces ServiceNow's role-based
     * access control (RBAC). This ensures that only incidents visible to the account used for authentication are
     * returned.
     * <p>
     * ServiceNow may limit the number of records returned in a single API response. To retrieve all available
     * incidents, this method implements paging using the {@code sysparm_limit} and {@code sysparm_offset} parameters.
     * This allows fetching large datasets reliably without hitting instance-imposed limits or degrading performance.
     *
     * @return list of all incidents visible to the authenticated user, or an empty list if no incidents are available
     */
    public List<IncidentDto> getAllIncidents() {
        List<IncidentDto> incidents = new ArrayList<>();
        int limit = 100;    // number of records per request
        int offset = 0;     // starting position for paging

        while (true) {
            // construct paged URL
            String pagedUrl = this.incidentUrl + "?sysparm_limit=" + limit + "&sysparm_offset=" + offset;

            ServiceNowResponse response = executeGetRequest(pagedUrl);

            if (response == null || response.getResult() == null || response.getResult().length == 0) {
                break; // no more records
            }

            // add the current page results
            incidents.addAll(Arrays.asList(response.getResult()));

            // debug log
            System.out.println("Fetched " + response.getResult().length + " incidents (offset " + offset + ")");

            // advanced offset
            offset += limit;
        }

        System.out.println("Total incidents fetched: " + incidents.size());
        return incidents;
    }

    /**
     * Retrieves incident(s) from ServiceNow by their incident number.
     * <p>
     * Note: Multiple incidents may share the same incident number.
     *
     * @param number incident number (e.g., "INC0012345")
     * @return list of matching IncidentDto objects; empty list if none found
     */
    public List<IncidentDto> getIncidentByNumber(String number) {
        // build url with query parameter incident number
        String query = "number=" + number;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowResponse response = executeGetRequest(url);

        // return the first incident if available, otherwise null
        return response != null && response.getResult() != null
                ? Arrays.asList(response.getResult())
                : new ArrayList<>(); // no incidents found, return empty list
    }

    /**
     * Retrieves a list of incidents from ServiceNow that were created within the specified time range.
     *
     * @param start start timestamp (inclusive) in the format "yyyy-MM-dd HH:mm:ss"
     * @param end end timestamp (inclusive) in the format "yyyy-MM-dd HH:mm:ss"
     * @return a {@link List} of {@link IncidentDto} objects representing the incidents found;
     *          returns an empty list if no incidents match the query.
     */
    public List<IncidentDto> getIncidentsByDateRange(String start, String end) {
        // https://www.ikconsulting.com/post/understanding-the-difference-between-created-and-opened-fields-in-servicenow
        String query = "sys_created_on>=" + start + "^sys_created_on<=" + end;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowResponse response = executeGetRequest(url);

        return response != null && response.getResult() != null
                ? Arrays.asList(response.getResult())
                : new ArrayList<>(); // no incidents found, return empty list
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
                : new ArrayList<>(); // no incidents found, return empty list
    }

    /**
     * Deletes a ServiceNow incident identified by its sys_id.
     *
     * @param sysId unique sys_id of the incident to delete
     * @return {@code true} if the incident was successfully deleted;
     *          {@code false} if the incident was not found
     */
    public boolean deleteIncidentBySysId(String sysId) {
        String url = this.incidentUrl + "/" + sysId;
        return executeDeleteRequest(url);
    }

    /**
     * Retrieves the sys_id of an incident by its number.
     *
     * @param number ServiceNow incident number (e.g., "INC0012345")
     * @return sys_id of the incident
     */
    public String getSysIdByIncidentNumber(String number) {
        String query = "number=" + number;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowResponse response = executeGetRequest(url);

        if (response == null || response.getResult() == null || response.getResult().length == 0) {
            throw new IllegalArgumentException("Incident not found: " + number);
        }

        return response.getResult()[0].getSysId();
    }
//    public String getSysIdByIncidentNumber(String number) {
//        String query = "number=" + number;
//        String url = this.incidentUrl + "?sysparm_query=" + query;
//
//        ServiceNowListResponse response = executeGetRequest(url);
//
//        if (response == null || response.getResult() == null || response.getResult().length == 0) {
//            throw new IllegalArgumentException("Incident not found: " + number);
//        }
//
//        return response.getResult()[0].getSysId();
//    }


    public IncidentResponseDto createIncident(IncidentRequestDto dto) {
        ServiceNowSingleResponse response = executePostRequest(this.incidentUrl, dto);

        if (response != null) {
            return response.getResult();
        }
        return null;
    }

    public IncidentResponseDto updateIncident(String sysId, IncidentRequestDto dto) {
        String url = this.incidentUrl + "/" + sysId;

        ServiceNowSingleResponse response = executePatchRequest(url, dto);

        if (response != null) {
            return response.getResult();
        }
        return null;
    }

    /**
     * Retrieves the sys_id of an incident by its number.
     *
     * @param number ServiceNow incident number (e.g., "INC0012345")
     * @return sys_id of the incident
     */

    /**
     Executes a Patch request for Updating
     */
    private ServiceNowSingleResponse executePatchRequest(String url, Object requestBody) {
        HttpHeaders headers = createHeaders();

        HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers);

        // RestTemplate.exchange() wandelt ein DTO automatisch korrekt in JSON um
        ResponseEntity<ServiceNowSingleResponse> response = restTemplate.exchange(
                url,
                HttpMethod.PATCH,
                entity,
                ServiceNowSingleResponse.class
        );
        return response.getBody();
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

    private ServiceNowSingleResponse executePostRequest(String url, Object requestBody)
    {
        HttpHeaders headers = createHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<ServiceNowSingleResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                ServiceNowSingleResponse.class
        );
        return response.getBody();
    }

    /**
     * Executes a DELETE request to the given ServiceNow API URL.
     *
     * @param url full URL including the sys_id
     * @return {@code true} if the deletion was successful (HTTP 2xx);
     *          {@code false} if the resource is not found (HTTP 404)
     */
    private boolean executeDeleteRequest(String url) {
        HttpHeaders headers = createHeaders();

        // Http entity with headers - no body needed for GET
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            // execute the API request and do not try to map it to a Java object (Void)
            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );
            // 2xx status codes mean successful deletion
            return response.getStatusCode().is2xxSuccessful();
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (HttpClientErrorException e) {
            // other HTTP errors (403, 500, etc.)
            throw new RuntimeException(
                    "Error executing DELETE request: " + e.getStatusCode() + " " + e.getResponseBodyAsString(), e
            );
        } catch (Exception e) {
            // any other exceptions
            throw new RuntimeException("Unexpected error executing DELETE request: " + e.getMessage(), e);
        }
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