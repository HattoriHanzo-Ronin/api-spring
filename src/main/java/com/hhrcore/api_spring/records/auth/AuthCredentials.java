package com.hhrcore.api_spring.records.auth;

import tools.jackson.databind.JsonNode;

/**
 * Authentication credentials passed through to the upstream API
 *
 * @author HattoriHanzo-Ronin
 */
public record AuthCredentials(JsonNode body) {

	@Override
	public String toString() {
		return "AuthCredentials[redacted]";
	}
}
