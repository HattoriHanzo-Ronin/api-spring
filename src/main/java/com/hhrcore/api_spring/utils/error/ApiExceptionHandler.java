package com.hhrcore.api_spring.utils.error;

import java.io.UncheckedIOException;
import com.hhrcore.api_spring.config.NodeRoutes;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import jakarta.servlet.http.HttpServletResponse;
import java.util.IdentityHashMap;
import java.util.Set;
import com.hhrcore.api_spring.records.utils.error.ApiErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Centralized API exception handling
 *
 * @author HattoriHanzo-Ronin
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(UpstreamApiException.class)
	ResponseEntity<byte[]> handleUpstream(UpstreamApiException exception) {
		return exception.getResponse();
	}

	@ExceptionHandler(ApiCommunicationException.class)
	ResponseEntity<ApiErrorResponse> handleCommunication(ApiCommunicationException exception) {
		ApiExceptionHandler.LOGGER.atWarn().addKeyValue("event", "upstreamCommunicationFailed")
				.addKeyValue("context", diagnosticDetails(exception)).log("Internal API communication failed");
		HttpStatus status = exception.isTimeout() ? HttpStatus.GATEWAY_TIMEOUT : HttpStatus.BAD_GATEWAY;
		String code = exception.isTimeout() ? "UPSTREAM_TIMEOUT" : "UPSTREAM_UNAVAILABLE";
		String message = exception.isTimeout() ? "El servicio interno tardó demasiado en responder" : "No se ha podido comunicar con el servicio interno";
		return ResponseEntity.status(status).body(new ApiErrorResponse(code, message));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception, HttpServletResponse response) {
		if (exception instanceof UncheckedIOException failure && response.isCommitted()) {
			throw failure;
		}

		ApiExceptionHandler.LOGGER.atError().addKeyValue("event", "unexpectedRequestFailed")
				.addKeyValue("context", diagnosticDetails(exception)).log("Unexpected Spring request failure");
		return ResponseEntity.internalServerError().body(ApiExceptionHandler.defaultError(HttpStatus.INTERNAL_SERVER_ERROR));
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		if (status.value() == HttpStatus.METHOD_NOT_ALLOWED.value() && request instanceof ServletWebRequest servlet) {
			HttpServletRequest incoming = servlet.getRequest();
			String path = incoming.getRequestURI().substring(incoming.getContextPath().length());
			if (NodeRoutes.containsPath(path)) {
				return super.handleExceptionInternal(exception, ApiExceptionHandler.defaultError(HttpStatus.NOT_FOUND),
						HttpHeaders.EMPTY, HttpStatus.NOT_FOUND, request);
			}
		}

		return super.handleExceptionInternal(exception, ApiExceptionHandler.defaultError(status), headers, status, request);
	}

	static ApiErrorResponse defaultError(HttpStatusCode status) {
		return switch (status.value()) {
			case 401 -> new ApiErrorResponse("AUTHENTICATION_REQUIRED", "Autenticación requerida");
			case 404 -> new ApiErrorResponse("ROUTE_NOT_FOUND", "Ruta no encontrada");
			case 405 -> new ApiErrorResponse("METHOD_NOT_ALLOWED", "Método no permitido");
			case 415 -> new ApiErrorResponse("UNSUPPORTED_MEDIA_TYPE", "Tipo de contenido no admitido");
			default -> status.is4xxClientError()
					? new ApiErrorResponse("VALIDATION_FAILED", "Solicitud no válida")
					: new ApiErrorResponse("INTERNAL_ERROR", "Error inesperado");
		};
	}


	private String diagnosticDetails(Throwable failure) {
		StringBuilder details = new StringBuilder();
		Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Throwable cause = failure; cause != null && visited.add(cause); cause = cause.getCause()) {
			details.append("Type: ").append(cause.getClass().getName()).append('\n');
			for (StackTraceElement frame : cause.getStackTrace()) {
				details.append("  at ").append(frame).append('\n');
			}
		}

		return details.toString();
	}
}
