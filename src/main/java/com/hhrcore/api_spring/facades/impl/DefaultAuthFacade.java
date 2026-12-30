package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.AuthFacade;
import com.hhrcore.api_spring.records.auth.AuthCredentials;
import com.hhrcore.api_spring.records.auth.AuthRevocation;
import com.hhrcore.api_spring.services.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/**
 * Authentication facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultAuthFacade implements AuthFacade {

	private final AuthService service;

	public DefaultAuthFacade(AuthService service) {
		this.service = service;
	}

	@Override
	public ResponseEntity<JsonNode> login(AuthCredentials credentials) {
		return service.login(credentials);
	}

	@Override
	public ResponseEntity<JsonNode> refresh(AuthCredentials credentials) {
		return service.refresh(credentials);
	}

	@Override
	public ResponseEntity<Void> logout(AuthRevocation revocation) {
		return service.logout(revocation);
	}
}
