package com.hhrcore.api_spring.controllers;

import com.hhrcore.api_spring.facades.AuthFacade;
import com.hhrcore.api_spring.records.auth.AuthCredentials;
import com.hhrcore.api_spring.records.auth.AuthRevocation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

/**
 * Bearer authentication endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthFacade facade;

	public AuthController(AuthFacade facade) {
		this.facade = facade;
	}

	@PostMapping
	public ResponseEntity<JsonNode> login(@RequestBody(required = false) JsonNode credentials) {
		return facade.login(new AuthCredentials(credentials));
	}

	@PostMapping("/refresh")
	public ResponseEntity<JsonNode> refresh(@RequestBody(required = false) JsonNode credentials) {
		return facade.refresh(new AuthCredentials(credentials));
	}

	@DeleteMapping
	public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization, @RequestBody(required = false) JsonNode body) {
		return facade.logout(new AuthRevocation(authorization, body));
	}
}
