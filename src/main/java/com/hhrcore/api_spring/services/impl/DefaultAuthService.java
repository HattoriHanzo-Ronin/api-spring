package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.records.auth.AuthCredentials;
import com.hhrcore.api_spring.records.auth.AuthRevocation;
import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import com.hhrcore.api_spring.services.AuthService;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/**
 * Node.js authentication service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultAuthService implements AuthService {

	private final ApiRequestHelper requests;

	public DefaultAuthService(ApiRequestHelper requests) {
		this.requests = requests;
	}

	@Override
	public ResponseEntity<JsonNode> login(AuthCredentials credentials) {
		return request(new ApiRequestParams<>(HttpMethod.POST, "/auth", null, null, jsonHeaders(), credentials.body(), ParameterizedTypeReference.forType(JsonNode.class)));
	}

	@Override
	public ResponseEntity<JsonNode> refresh(AuthCredentials credentials) {
		return request(new ApiRequestParams<>(HttpMethod.POST, "/auth/refresh", null, null, jsonHeaders(), credentials.body(), ParameterizedTypeReference.forType(JsonNode.class)));
	}

	@Override
	public ResponseEntity<Void> logout(AuthRevocation revocation) {
		HttpHeaders headers = jsonHeaders();
		headers.set(HttpHeaders.AUTHORIZATION, revocation.authorization());
		return request(new ApiRequestParams<>(HttpMethod.DELETE, "/auth", null, null, headers, revocation.body(), ParameterizedTypeReference.forType(Void.class)));
	}

	private <T> ResponseEntity<T> request(ApiRequestParams<T> params) {
		ResponseEntity<T> upstream = requests.request(params);
		HttpHeaders headers = new HttpHeaders();
		headers.addAll(upstream.getHeaders());
		headers.setCacheControl("no-store");
		return new ResponseEntity<>(upstream.getBody(), headers, upstream.getStatusCode());
	}

	private HttpHeaders jsonHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return headers;
	}
}
