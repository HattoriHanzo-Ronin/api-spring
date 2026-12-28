package com.hhrcore.api_spring.utils.error;

import com.hhrcore.api_spring.utils.HttpHeadersUtils;
import org.springframework.http.ResponseEntity;

/**
 * Upstream API error response
 *
 * @author HattoriHanzo-Ronin
 */
public class UpstreamApiException extends RuntimeException {

	private final ResponseEntity<byte[]> response;

	/**
	 * Creates an exception from an upstream error response
	 *
	 * @param response Upstream status, headers and raw error body
	 */
	public UpstreamApiException(ResponseEntity<byte[]> response) {
		super("Internal API returned an HTTP error");
		byte[] body = response.getBody();
		this.response = new ResponseEntity<>(body == null ? null : body.clone(), HttpHeadersUtils.copyEndToEnd(response.getHeaders()), response.getStatusCode());
	}

	/**
	 * Returns the upstream error response
	 *
	 * @return Status, headers and an independent copy of the error body
	 */
	public ResponseEntity<byte[]> getResponse() {
		byte[] body = response.getBody();
		return new ResponseEntity<>(body == null ? null : body.clone(), response.getHeaders(), response.getStatusCode());
	}
}
