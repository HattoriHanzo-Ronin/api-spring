package com.hhrcore.api_spring.config;

import java.util.List;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Required application environment settings
 *
 * @author HattoriHanzo-Ronin
 */
public final class RequiredEnvironmentVariables implements EnvironmentPostProcessor {

	private static final List<String> REQUIRED_VARIABLES = List.of(
			"NODE_API_URL", "ROUTER_CPANEL_URL", "NODE_API_CONNECT_TIMEOUT", "NODE_API_REQUEST_TIMEOUT", "SERVER_PORT",
			"LOG_LEVEL", "APP_LOG_LEVEL", "LOG_DIRECTORY", "LOG_RETENTION_DAYS",
			"AUTH_ALLOWED_ORIGINS", "AUTH_ACCESS_COOKIE_MAX_AGE", "AUTH_REFRESH_COOKIE_MAX_AGE"
	);

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		for (String name : RequiredEnvironmentVariables.REQUIRED_VARIABLES) {
			String value = environment.getProperty(name);
			if (value == null || value.isBlank()) {
				throw new IllegalStateException("Missing required environment variable: " + name);
			}
		}
	}
}
