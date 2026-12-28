package com.hhrcore.api_spring.config;

import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Node.js connection settings
 *
 * @param baseUrl Internal HTTP(S) base URL without credentials, query or fragment
 * @param connectTimeout Connection establishment timeout of at least one millisecond
 * @param requestTimeout Request/read timeout of at least one millisecond
 * @author HattoriHanzo-Ronin
 */
@ConfigurationProperties("api.node")
public record NodeApiProperties(URI baseUrl, Duration connectTimeout, Duration requestTimeout) {

	public NodeApiProperties {
		if (baseUrl == null || baseUrl.getHost() == null || baseUrl.getUserInfo() != null || baseUrl.getQuery() != null || baseUrl.getFragment() != null
				|| !("http".equalsIgnoreCase(baseUrl.getScheme()) || "https".equalsIgnoreCase(baseUrl.getScheme()))) {
			throw new IllegalArgumentException("api.node.base-url requires an HTTP(S) URL without credentials, query or fragment");
		}

		NodeApiProperties.validateTimeout(connectTimeout, "api.node.connect-timeout");
		NodeApiProperties.validateTimeout(requestTimeout, "api.node.request-timeout");
	}

	private static void validateTimeout(Duration value, String property) {
		if (value == null || value.isNegative() || value.isZero() || value.toMillis() < 1) {
			throw new IllegalArgumentException(property + " must be at least one millisecond");
		}
	}
}
