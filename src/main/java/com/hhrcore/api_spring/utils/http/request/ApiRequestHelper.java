package com.hhrcore.api_spring.utils.http.request;

import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import com.hhrcore.api_spring.records.utils.http.ProxyRequest;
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

	/**
	 * Forwards a request and consumes its upstream response without buffering the body
	 *
	 * @param request Public route, headers and optional input stream
	 * @param writer Response writer called before closing the upstream exchange
	 */
	void forward(ProxyRequest request, ProxyResponseWriter writer);

	/**
	 * Forwards an operation without the regular request deadline while retaining the connection timeout
	 *
	 * @param request Public route, headers and optional input stream
	 * @param writer Response writer called before closing the upstream exchange
	 */
	void forwardWithoutRequestTimeout(ProxyRequest request, ProxyResponseWriter writer);
}
