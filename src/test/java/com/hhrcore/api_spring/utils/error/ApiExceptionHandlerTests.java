package com.hhrcore.api_spring.utils.error;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.ServletWebRequest;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ApiExceptionHandlerTests {

	private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new FailureController()).setControllerAdvice(new ApiExceptionHandler()).build();

	@Test
	void preservesUpstreamErrorStatusBodyAndHeaders() throws Exception {
		mvc.perform(get("/upstream")).andExpect(status().isForbidden()).andExpect(header().string("Data-Version", "v1"))
				.andExpect(content().json("{\"code\":\"ACL_PERMISSION_DENIED\",\"message\":\"Denied\"}"));
	}

	@Test
	void returnsSafeSpringErrorsAndPreservesMvcStatuses() throws Exception {
		mvc.perform(get("/connection")).andExpect(status().isBadGateway()).andExpect(jsonPath("$.code").value("UPSTREAM_UNAVAILABLE")).andExpect(jsonPath("$.message").value("No se ha podido comunicar con el servicio interno"));
		mvc.perform(get("/timeout")).andExpect(status().isGatewayTimeout()).andExpect(jsonPath("$.code").value("UPSTREAM_TIMEOUT")).andExpect(jsonPath("$.message").value("El servicio interno tardó demasiado en responder"));
		mvc.perform(get("/unexpected")).andExpect(status().isInternalServerError()).andExpect(content().json("{\"code\":\"INTERNAL_ERROR\",\"message\":\"Error inesperado\"}"));
		mvc.perform(post("/upstream")).andExpect(status().isMethodNotAllowed()).andExpect(header().string("Allow", "GET")).andExpect(jsonPath("$.message").value("Método no permitido"));
		mvc.perform(get("/missing")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ROUTE_NOT_FOUND")).andExpect(jsonPath("$.message").value("Ruta no encontrada"));
	}

	@Test
	void returnsSpanishDescriptionForServletFallback() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 500);
		request.setAttribute(RequestDispatcher.ERROR_MESSAGE, "Sensitive internal message");

		assertThat(new ApiErrorAttributes().getErrorAttributes(new ServletWebRequest(request), ErrorAttributeOptions.defaults()))
				.containsEntry("status", 500).containsEntry("error", "Error inesperado").doesNotContainKey("message");
	}

	@Test
	void doesNotDuplicateUpstreamLogsOrLeakSecretsInSpringDiagnostics() throws Exception {
		Logger logger = (Logger) LoggerFactory.getLogger(ApiExceptionHandler.class);
		ListAppender<ILoggingEvent> appender = new ListAppender<>();
		appender.start();
		logger.addAppender(appender);
		try {
			mvc.perform(get("/upstream"));
			assertThat(appender.list).isEmpty();
			mvc.perform(get("/connection"));
			mvc.perform(get("/unexpected"));
			assertThat(appender.list).hasSize(2).allSatisfy(event -> {
				assertThat(event.getFormattedMessage()).doesNotContain("password=secret", "cookie=secret", "token=secret");
				assertThat(event.getKeyValuePairs()).anySatisfy(pair -> {
					assertThat(pair.key).isEqualTo("context");
					assertThat(pair.value.toString()).contains("Type:", "  at ").doesNotContain("password=secret", "cookie=secret", "token=secret");
				});
				assertThat(event.getThrowableProxy()).isNull();
			});
		} finally {
			logger.detachAppender(appender);
			appender.stop();
		}
	}

	@RestController
	static class FailureController {

		@GetMapping("/upstream")
		void upstream() {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Data-Version", "v1");
			throw new UpstreamApiException(new ResponseEntity<>("{\"code\":\"ACL_PERMISSION_DENIED\",\"message\":\"Denied\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8), headers, HttpStatus.FORBIDDEN));
		}

		@GetMapping("/connection")
		void connection() {
			throw new ApiCommunicationException(false, new RuntimeException("password=secret"));
		}

		@GetMapping("/timeout")
		void timeout() {
			throw new ApiCommunicationException(true, new RuntimeException("token=secret"));
		}

		@GetMapping("/unexpected")
		void unexpected() {
			throw new IllegalStateException("cookie=secret");
		}
	}
}
