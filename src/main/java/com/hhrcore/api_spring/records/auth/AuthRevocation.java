package com.hhrcore.api_spring.records.auth;

import tools.jackson.databind.JsonNode;

/**
 * Upstream session revocation parameters
 *
 * @author HattoriHanzo-Ronin
 */
public record AuthRevocation(String authorization, JsonNode body) {

	@Override
	public String toString() {
		return "AuthRevocation[redacted]";
	}
}
