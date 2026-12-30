package com.hhrcore.api_spring;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.mock.env.MockEnvironment;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class ApiSpringApplicationTests {

	@TempDir
	Path logDirectory;

	@Test
	void writesOneJsonLogRecordToTheUtcDailyFile() throws IOException {
		try (var context = application(environment(null, null)).run()) {
			var logger = LoggerFactory.getLogger(ApiSpringApplicationTests.class);
			logger.info("Console-only event");
			logger.atWarn().addKeyValue("event", "testEvent").addKeyValue("context", "First line\nSecond line").log("Qué pasó");
		}

		List<Path> files;
		try (var paths = Files.walk(logDirectory)) {
			files = paths.filter(Files::isRegularFile).toList();
		}

		assertThat(files).hasSize(1);
		Path file = files.getFirst();
		List<String> lines = Files.readAllLines(file);
		assertThat(lines).hasSize(1);
		JsonNode record = new ObjectMapper().readTree(lines.getFirst());
		String timestamp = record.get("timestamp").asString();
		assertThat(timestamp).endsWith("Z");
		assertThat(file.getParent().getFileName().toString()).isEqualTo(timestamp.substring(0, 7));
		assertThat(file.getFileName().toString()).isEqualTo(timestamp.substring(0, 10) + ".log");
		assertThat(record.get("service").asString()).isEqualTo("api-spring");
		assertThat(record.get("level").asString()).isEqualTo("warn");
		assertThat(record.get("source").asString()).isEqualTo("ApiSpringApplicationTests");
		assertThat(record.get("event").asString()).isEqualTo("testEvent");
		assertThat(record.get("message").asString()).isEqualTo("Qué pasó");
		assertThat(record.get("context").asString()).isEqualTo("First line\nSecond line");
	}

	@ParameterizedTest
	@CsvSource(value = {
			"LOG_LEVEL,<missing>", "LOG_LEVEL,''", "LOG_DIRECTORY,<missing>", "LOG_DIRECTORY,''",
			"LOG_RETENTION_DAYS,<missing>", "LOG_RETENTION_DAYS,''"
	}, nullValues = "<missing>")
	void rejectsMissingOrEmptyLoggingSettings(String name, String value) {
		SpringApplication application = application(environment(name, value));
		assertThatIllegalStateException().isThrownBy(application::run)
				.withMessage("Missing required environment variable: " + name);
	}

	private MockEnvironment environment(String name, String value) {
		MockEnvironment environment = new MockEnvironment().withProperty("AUTH_ALLOWED_ORIGINS", "https://app.example.test")
				.withProperty("AUTH_ACCESS_COOKIE_MAX_AGE", "15m").withProperty("AUTH_REFRESH_COOKIE_MAX_AGE", "7d");
		Map.of("NODE_API_URL", "http://127.0.0.1:19090", "ROUTER_CPANEL_URL", "http://127.0.0.1:19091", "NODE_API_CONNECT_TIMEOUT", "1s", "NODE_API_REQUEST_TIMEOUT", "1s",
				"SERVER_PORT", "0", "LOG_LEVEL", "INFO", "APP_LOG_LEVEL", "INFO",
				"LOG_DIRECTORY", logDirectory.toString(), "LOG_RETENTION_DAYS", "14").forEach((key, setting) -> {
			if (!key.equals(name)) {
				environment.setProperty(key, setting);
			}
		});
		if (name != null && value != null) {
			environment.setProperty(name, value);
		}

		return environment;
	}

	private SpringApplication application(MockEnvironment environment) {
		SpringApplication application = new SpringApplication(ApiSpringApplication.class);
		application.setWebApplicationType(WebApplicationType.NONE);
		application.setEnvironment(environment);
		return application;
	}
}
