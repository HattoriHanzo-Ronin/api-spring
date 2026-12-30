package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.auth.AuthCredentials;
import com.hhrcore.api_spring.records.auth.AuthRevocation;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;

/**
 * Authentication service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface AuthService {

	/**
	 * Starts a session using the submitted credentials
	 *
	 * @param credentials Upstream login payload
	 * @return Upstream session response
	 */
	ResponseEntity<JsonNode> login(AuthCredentials credentials);

	/**
	 * Rotates a session using its refresh token
	 *
	 * @param credentials Upstream refresh payload
	 * @return Upstream session response
	 */
	ResponseEntity<JsonNode> refresh(AuthCredentials credentials);

	/**
	 * Revokes a session through the upstream API
	 *
	 * @param revocation Bearer credential and upstream logout payload
	 * @return Upstream revocation response
	 */
	ResponseEntity<Void> logout(AuthRevocation revocation);
}
