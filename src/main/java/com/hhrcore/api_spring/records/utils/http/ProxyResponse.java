package com.hhrcore.api_spring.records.utils.http;

import java.io.InputStream;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;

/**
 * Upstream response available during a proxy exchange
 *
 * @author HattoriHanzo-Ronin
 */
public record ProxyResponse(HttpStatusCode status, HttpHeaders headers, InputStream body) {

	@Override
	public String toString() {
		return "ProxyResponse[status=" + status.value() + "]";
	}
}
