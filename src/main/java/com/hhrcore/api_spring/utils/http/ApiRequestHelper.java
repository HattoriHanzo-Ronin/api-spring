package com.hhrcore.api_spring.utils.http;

import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import org.springframework.http.ResponseEntity;

/**
 * Internal API requests
 *
 * @author HattoriHanzo-Ronin
 */
public interface ApiRequestHelper {

	/**
	 * Returns the response to an internal API request
	 *
	 * @param <T> Complete response body type
	 * @param params Request contract, including its response type
	 * @return Body, HTTP status and end-to-end headers
	 * @throws com.hhrcore.api_spring.utils.error.UpstreamApiException When the upstream returns an HTTP error
	 * @throws com.hhrcore.api_spring.utils.error.ApiCommunicationException When transport or decoding fails
	 */
	<T> ResponseEntity<T> request(ApiRequestParams<T> params);
}
