package com.itsm.itsmbeleg.client;

import com.itsm.itsmbeleg.dto.incident.IncidentRequestDto;
import com.itsm.itsmbeleg.dto.incident.IncidentResponseDto;
import com.itsm.itsmbeleg.dto.servicenow.ServiceNowListResponse;
import com.itsm.itsmbeleg.dto.servicenow.ServiceNowSingleResponse;
import com.itsm.itsmbeleg.exception.IncidentNotFoundException;
import io.github.cdimascio.dotenv.Dotenv;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.*;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

import java.util.*;
import java.util.Base64;

/**
 * Client for communicating with the ServiceNow REST API.
 * <p>
 * Encapsulates all HTTP calls to ServiceNOW (GET, POST, PATCH, DELETE), handles authentication, builds URLs with
 * query parameters for specific incidents, and maps JSON responses to Java objects (IncidentResponseDto).
 * <p>
 * <strong>Note:</strong>
 * Response DTOs returned by this client are internal and must be maped to domain or application DTOs in the
 * service layer.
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
     * password. Initializes the RestTemplate for making HTTP requests - makes sure that PATCH is enabled.
     */
    public ServiceNowClient() {
        // load .env file if not missing (for test stage needed)
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        //load variables depending on SystemVars or .env
        String instanceName = System.getenv("SN_INSTANCE");
        if (instanceName == null) instanceName = dotenv.get("SERVICENOW_INSTANCE");

        this.username = (System.getenv("SN_USER") != null)
                ? System.getenv("SN_USER") : dotenv.get("SERVICENOW_USER");
        this.password = (System.getenv("SN_PASS") != null)
                ? System.getenv("SN_PASS") : dotenv.get("SERVICENOW_PASSWORD");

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
     * @return {@link List} of all incidents visible to the authenticated user, or an empty list if no incidents are available
     */
    public List<IncidentResponseDto> getAllIncidents() {
        /*
         * LinkedHashMap to keep only the latest incident per incident number
         * (in case of incidents with the same number, preserves insertion order)
         */
        Map<String, IncidentResponseDto> uniqueIncidents = new LinkedHashMap<>();
        int limit = 100;    // number of records per request
        int offset = 0;     // starting position for paging

        while (true) {
            // construct paged URL
            String pagedUrl = this.incidentUrl + "?sysparm_limit=" + limit
                    + "&sysparm_offset=" + offset
                    + "&sysparm_query=" + "ORDERBYDESCsys_created_on";

            ServiceNowListResponse response = executeGetRequest(pagedUrl);

            if (response == null || response.getResult() == null || response.getResult().isEmpty()) {
                break; // no more records
            }

            // only add latest incidents in case of same incident number
            for (IncidentResponseDto incident : response.getResult()) {
                uniqueIncidents.putIfAbsent(incident.getNumber(), incident);
            }

            // debug log
            System.out.println("Fetched " + response.getResult().size() + " incidents (offset " + offset + ")");

            // advanced offset
            offset += limit;
        }

        System.out.println("Total incidents fetched: " + uniqueIncidents.size());
        return new ArrayList<>(uniqueIncidents.values());
    }

    /**
     * Retrieves incident(s) from ServiceNow by their incident number.
     * <p>
     * <strong>Note:</strong>
     * Multiple incidents may share the same incident number.
     *
     * @param number incident number (e.g., "INC0012345")
     * @return {@link List} of matching IncidentDto objects; empty list if none found
     */
    public List<IncidentResponseDto> getIncidentByNumber(String number) {
        // build url with query parameter incident number
        String query = "number=" + number + "^ORDERBYDESCsys_created_on";
        String url = this.incidentUrl + "?sysparm_query=" + query + "&sysparm_limit=1";

        /*
         * return as a list for consistency with other get methods inside the controller
         * even though only one incident with this number should be returned
         */
        ServiceNowListResponse response = executeGetRequest(url);

        // return the first incident if available, otherwise empty list
        return response != null && response.getResult() != null
                ? response.getResult()
                : new ArrayList<>();
    }

    /**
     * Retrieves a list of incidents from ServiceNow that were created within the specified time range.
     *
     * @param start start timestamp (inclusive) in the format "yyyy-MM-dd HH:mm:ss"
     * @param end end timestamp (inclusive) in the format "yyyy-MM-dd HH:mm:ss"
     * @return a {@link List} of {@link IncidentResponseDto} objects representing the incidents found;
     *          returns an empty list if no incidents match the query.
     */
    public List<IncidentResponseDto> getIncidentsByDateRange(String start, String end) {
        // https://www.ikconsulting.com/post/understanding-the-difference-between-created-and-opened-fields-in-servicenow
        String query = "sys_created_on>=" + start + "^sys_created_on<=" + end;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowListResponse response = executeGetRequest(url);

        return response != null && response.getResult() != null
                ? response.getResult()
                : new ArrayList<>(); // no incidents found, return empty list
    }

    /**
     * Retrieves a list of incidents from ServiceNow filtered by their state.
     *
     * @param stateId numeric ID representing the incident state
     * @return {@link List} of IncidentDto objects matching the given state;
     *          an empty {@link List} if no incidents are found.
     */
    public List<IncidentResponseDto> getIncidentsByState(int stateId) {
        String query = "state=" + stateId;
        String url = this.incidentUrl + "?sysparm_query=" + query;

        ServiceNowListResponse response = executeGetRequest(url);

        return response != null && response.getResult() != null
                ? response.getResult()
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
        /*
         * query incidents by number, ordered by creation date descending
         * limit 1 ensures only the newest incident is returned
         * if multiple exist, the sys_id of the latest is returned
         */
        String query = "number=" + number + "^ORDERBYDESCsys_created_on";
        String url = this.incidentUrl + "?sysparm_query=" + query + "&sysparm_limit=1";

        ServiceNowListResponse response = executeGetRequest(url);

        // check if the incident exists, if not, throw an exception
        if (response == null || response.getResult() == null || response.getResult().isEmpty()) {
            throw new IncidentNotFoundException(number);
        }

        return response.getResult().getFirst().getSysId();
    }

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

        return response.getResult();
    }

    /**
     * Executes a PATCH request to the given ServiceNow API URL for Updating.
     *
     * @param url full ServiceNow API URL
     * @param requestBody request payload to send
     * @return {@link ServiceNowSingleResponse} containing the updated incident
     */
    private ServiceNowSingleResponse executePatchRequest(String url, IncidentRequestDto requestBody) {
        HttpHeaders headers = createHeaders();

        HttpEntity<IncidentRequestDto> entity = new HttpEntity<>(requestBody, headers);

        // RestTemplate.exchange() wandelt ein DTO automatisch korrekt in JSON um
        ResponseEntity<ServiceNowSingleResponse> response = restTemplate.exchange(
                url,
                HttpMethod.PATCH,
                entity,
                ServiceNowSingleResponse.class
        );

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Body: " + response.getBody());

        ServiceNowSingleResponse body = response.getBody();

        // TODO: improve exception?!
        if (body == null || body.getResult() == null) {
            // throw new IllegalArgumentException("Patch request failed: " + url);
            throw new IllegalArgumentException("No incident returned from ServiceNow PATCH request");
        }

        return body;
    }

    /**
     * Executes a GET request to the given ServiceNow API URL.
     *
     * @param url full URL including any query parameters.
     * @return a {@link ServiceNowListResponse} containing the results returned by the API.
     */
    private ServiceNowListResponse executeGetRequest(String url) {
        HttpHeaders headers = createHeaders();

        // Http entity with headers - no body needed for GET
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // execute the API request and map JSON to ServiceNowResponse
        ResponseEntity<ServiceNowListResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                ServiceNowListResponse.class
        );

        return response.getBody();
    }

    private ServiceNowSingleResponse executePostRequest(String url, IncidentRequestDto requestBody) {
        HttpHeaders headers = createHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<IncidentRequestDto> entity = new HttpEntity<>(requestBody, headers);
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
}