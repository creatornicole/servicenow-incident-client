package com.itsm.itsmbeleg.client;

import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClientException;

import java.io.IOException;

/**
 * Custom implementation of {@link ResponseErrorHandler} for a RestTemplate.
 * <p>
 * This handler ignores HTTP 404 (Not Found) responses. In the context of this application, a 404 indicates that no
 * incident was found, which is expected behavior and should not be treated as a server error. All other HTTP error
 * responses (4xx and 5xx) will still trigger exceptions.
 *
 * @see <a href="https://codingtechroom.com/question/configure-spring-resttemplate-return-null-404">
 *     How to Configure Spring's RestTemplate to Return Null for 404 HTTP Status Codes
 * </a>
 */
public class CustomResponseErrorHandler implements ResponseErrorHandler {

    /**
     * Determines whether the given response has an error.
     * <p>
     * HTTP 404 (Not Found) is explicitly ignored and will not be considered an error because a missing incident should
     * not result in a failure. All other 4xx and 5xx responses are considered errors.
     *
     * @param response HTTP response to inspect
     * @return {@code true} if the response is an error (except 404), {@code false} otherwise
     * @throws IOException if an I/O error occurs
     */
    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        return response.getStatusCode() != HttpStatus.NOT_FOUND;
    }

    /**
     * Handles an error in the given response.
     * <p>
     * If the reponse is a 404 (Not Found), this method does nothing, effectively ignoring the error, because it means
     * no incident was found and should not throw a server error. For all other error responses, a
     * {@link RestClientException} is thrown.
     *
     * @param response HTTP response to handle
     * @throws IOException if an I/O error occurs
     */
    public void handleError(ClientHttpResponse response) throws IOException {
        if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
            // return null rather than throwing an exception
            return;
        }
        throw new RestClientException("Error: " + response.getStatusCode());
    }
}
