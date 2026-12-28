package com.hhrcore.api_spring.records.utils.http;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/**
 * Internal HTTP request contract
 *
 * @param method HTTP method
 * @param path Origin-relative path template
 * @param pathVariables Raw path variable values
 * @param query Raw query values, including repeated parameters
 * @param headers Explicit application headers, including Authorization when needed
 * @param body Optional request body
 * @param responseType Complete response type, including generic arguments; Void for a bodyless contract
 * @param <T> Response body type
 * @author HattoriHanzo-Ronin
 */
public record ApiRequestParams<T>(HttpMethod method, String path, Map<String, ?> pathVariables,
		MultiValueMap<String, String> query, HttpHeaders headers, Object body, ParameterizedTypeReference<T> responseType) {

	public ApiRequestParams {
		Objects.requireNonNull(method, "method");
		Objects.requireNonNull(path, "path");
		Objects.requireNonNull(responseType, "responseType");
		if (!path.startsWith("/") || path.startsWith("//") || path.contains(":") || path.contains("?") || path.contains("#") || path.contains("\\")) {
			throw new IllegalArgumentException("Path must be an origin-relative template");
		}

		pathVariables = pathVariables == null ? Map.of() : Map.copyOf(pathVariables);
		query = query == null ? new LinkedMultiValueMap<>() : new LinkedMultiValueMap<>(query).deepCopy();
		query = CollectionUtils.unmodifiableMultiValueMap(query);
		HttpHeaders headerCopy = new HttpHeaders();
		if (headers != null) {
			headers.forEach((name, values) -> headerCopy.put(name, List.copyOf(values)));
		}

		headers = HttpHeaders.readOnlyHttpHeaders(headerCopy);
	}

	@Override
	public String toString() {
		return "ApiRequestParams[method=" + method + "]";
	}
}
