package com.hhrcore.api_spring.controllers;

import java.time.Duration;
import com.hhrcore.api_spring.records.auth.AuthCredentials;
import com.hhrcore.api_spring.records.auth.AuthRevocation;
import com.hhrcore.api_spring.records.auth.WebAuthDependencies;
import com.hhrcore.api_spring.utils.AuthCookieUtils;
import com.hhrcore.api_spring.utils.error.ApiCommunicationException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Cookie authentication endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
@RequestMapping("/auth/web")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebAuthController {

	private final WebAuthDependencies dependencies;

	public WebAuthController(WebAuthDependencies dependencies) {
		this.dependencies = dependencies;
	}

	@GetMapping("/csrf")
	public ResponseEntity<CsrfToken> csrf(CsrfToken token) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(token);
	}

	@PostMapping
	public ResponseEntity<JsonNode> login(@RequestBody(required = false) JsonNode credentials) {
		return browserSession(dependencies.facade().login(new AuthCredentials(credentials)));
	}

	@PostMapping("/refresh")
	public ResponseEntity<JsonNode> refresh(@CookieValue(name = AuthCookieUtils.REFRESH_COOKIE, required = false) String refreshToken) {
		return browserSession(dependencies.facade().refresh(new AuthCredentials(refreshBody(refreshToken))));
	}

	@DeleteMapping
	public ResponseEntity<Void> logout(@CookieValue(AuthCookieUtils.ACCESS_COOKIE) String accessToken,
			@CookieValue(name = AuthCookieUtils.REFRESH_COOKIE, required = false) String refreshToken) {
		ResponseEntity<Void> upstream = dependencies.facade().logout(new AuthRevocation("Bearer " + accessToken, refreshBody(refreshToken)));
		if (upstream.getStatusCode().value() != HttpStatus.NO_CONTENT.value()) {
			throw new ApiCommunicationException(false, new IllegalStateException("Invalid revocation response from the upstream API"));
		}

		return ResponseEntity.status(upstream.getStatusCode()).cacheControl(CacheControl.noStore()).headers(headers -> {
			headers.add(HttpHeaders.SET_COOKIE, AuthCookieUtils.create(AuthCookieUtils.ACCESS_COOKIE, "", Duration.ZERO).toString());
			headers.add(HttpHeaders.SET_COOKIE, AuthCookieUtils.create(AuthCookieUtils.REFRESH_COOKIE, "", Duration.ZERO).toString());
			headers.add(HttpHeaders.SET_COOKIE, AuthCookieUtils.create(AuthCookieUtils.CSRF_COOKIE, "", Duration.ZERO).toString());
		}).build();
	}

	private JsonNode refreshBody(String refreshToken) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}

		return JsonNodeFactory.instance.objectNode().put("refreshToken", refreshToken);
	}

	private ResponseEntity<JsonNode> browserSession(ResponseEntity<JsonNode> upstream) {
		JsonNode body = upstream.getBody();
		if (!upstream.getStatusCode().is2xxSuccessful() || body == null || !body.path("user").isObject()
				|| !body.path("accessToken").isTextual() || !body.path("refreshToken").isTextual()
				|| body.path("accessToken").asString().isBlank() || body.path("refreshToken").asString().isBlank()) {
			throw new ApiCommunicationException(false, new IllegalStateException("Invalid authentication response from the upstream API"));
		}

		return ResponseEntity.status(upstream.getStatusCode()).cacheControl(CacheControl.noStore()).headers(headers -> {
			headers.add(HttpHeaders.SET_COOKIE, AuthCookieUtils.create(AuthCookieUtils.ACCESS_COOKIE, body.path("accessToken").asString(),
					dependencies.properties().accessCookieMaxAge()).toString());
			headers.add(HttpHeaders.SET_COOKIE, AuthCookieUtils.create(AuthCookieUtils.REFRESH_COOKIE, body.path("refreshToken").asString(),
					dependencies.properties().refreshCookieMaxAge()).toString());
		}).body(JsonNodeFactory.instance.objectNode().set("user", body.path("user")));
	}
}
