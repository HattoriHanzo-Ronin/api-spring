package com.hhrcore.api_spring.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application log file settings
 *
 * @param directory Directory for the application's daily JSON log files
 * @param retentionDays Positive number of daily log periods to retain
 * @author HattoriHanzo-Ronin
 */
@ConfigurationProperties("app.logs")
public record LogFileProperties(Path directory, int retentionDays) {

	public LogFileProperties {
		if (directory == null || directory.toString().isBlank()) {
			throw new IllegalArgumentException("LOG_DIRECTORY must be set");
		}

		if (retentionDays < 1) {
			throw new IllegalArgumentException("LOG_RETENTION_DAYS must be positive");
		}
	}
}
