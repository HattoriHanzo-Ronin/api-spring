package com.hhrcore.api_spring.config;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Browser authentication settings
 *
 * @author HattoriHanzo-Ronin
 */
@ConfigurationProperties("app.auth")
public record AuthProperties(List<String> allowedOrigins, Duration accessCookieMaxAge, Duration refreshCookieMaxAge) {

	public AuthProperties {
		if (allowedOrigins == null || allowedOrigins.isEmpty() || allowedOrigins.stream().anyMatch(origin -> !AuthProperties.isOrigin(origin))) {
			throw new IllegalArgumentException("AUTH_ALLOWED_ORIGINS requires exact HTTP(S) origins without a path");
		}

		allowedOrigins = List.copyOf(allowedOrigins);
		AuthProperties.validateMaxAge(accessCookieMaxAge, "AUTH_ACCESS_COOKIE_MAX_AGE");
		AuthProperties.validateMaxAge(refreshCookieMaxAge, "AUTH_REFRESH_COOKIE_MAX_AGE");
	}

	private static boolean isOrigin(String origin) {
		try {
			URI uri = URI.create(origin);
			return uri.getHost() != null && uri.getRawUserInfo() == null && uri.getRawPath().isEmpty()
					&& uri.getRawQuery() == null && uri.getRawFragment() == null && uri.getPort() <= 65535
					&& ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()));
		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	private static void validateMaxAge(Duration value, String variable) {
		if (value == null || value.compareTo(Duration.ofSeconds(1)) < 0) {
			throw new IllegalArgumentException(variable + " must be at least one second");
		}
	}
}
