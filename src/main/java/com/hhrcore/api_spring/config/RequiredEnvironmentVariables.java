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
			"NODE_API_URL", "NODE_API_CONNECT_TIMEOUT", "NODE_API_REQUEST_TIMEOUT", "SERVER_PORT",
			"LOG_LEVEL", "APP_LOG_LEVEL", "LOG_DIRECTORY", "LOG_RETENTION_DAYS"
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
