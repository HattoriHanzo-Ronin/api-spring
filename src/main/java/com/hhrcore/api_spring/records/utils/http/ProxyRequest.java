package com.hhrcore.api_spring.records.utils.http;

import java.io.InputStream;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

/**
 * Transparent upstream HTTP request
 *
 * @author HattoriHanzo-Ronin
 */
public record ProxyRequest(HttpMethod method, String encodedPath, String rawQuery, HttpHeaders headers,
		InputStream body, long contentLength) {

	@Override
	public String toString() {
		return "ProxyRequest[method=" + method + "]";
	}
}
