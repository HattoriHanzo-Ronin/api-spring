package com.hhrcore.api_spring.utils.http.impl;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.hhrcore.api_spring.utils.HttpHeadersUtils;
import com.hhrcore.api_spring.utils.error.ApiCommunicationException;
import com.hhrcore.api_spring.utils.error.UpstreamApiException;
import com.hhrcore.api_spring.utils.http.ApiRequestHelper;
import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

/**
 * Node.js API communication
 *
 * @author HattoriHanzo-Ronin
 */
public class NodeApiRequestHelper implements ApiRequestHelper {

	private final RestClient client;

	public NodeApiRequestHelper(RestClient client) {
		this.client = client;
	}

	@Override
	public <T> ResponseEntity<T> request(ApiRequestParams<T> params) {
		try {
			RestClient.RequestBodySpec outgoing = client.method(params.method()).uri(builder -> buildUri(builder, params))
					.headers(headers -> headers.addAll(HttpHeadersUtils.copyEndToEnd(params.headers())));
			if (params.body() != null) {
				outgoing.body(params.body());
			}

			return outgoing.exchange((sent, response) -> {
				if (response.getStatusCode().isError()) {
					throw mapError(response);
				}

				return new ResponseEntity<>(response.bodyTo(params.responseType()), HttpHeadersUtils.copyEndToEnd(response.getHeaders()), response.getStatusCode());
			});
		} catch (ResourceAccessException exception) {
			throw new ApiCommunicationException(isTimeout(exception), exception);
		} catch (RestClientException exception) {
			throw new ApiCommunicationException(false, exception);
		}
	}

	private URI buildUri(UriBuilder builder, ApiRequestParams<?> params) {
		builder.path(params.path());
		Map<String, Object> variables = new HashMap<>(params.pathVariables());
		int index = 0;
		for (Map.Entry<String, List<String>> parameter : params.query().entrySet()) {
			for (String value : parameter.getValue()) {
				String name;
				do {
					name = "_query" + index++;
				} while (variables.containsKey(name));
				variables.put(name, value);
				builder.queryParam(parameter.getKey(), "{" + name + "}");
			}
		}

		return builder.build(variables);
	}

	private UpstreamApiException mapError(ClientHttpResponse response) throws IOException {
		return new UpstreamApiException(new ResponseEntity<>(response.getBody().readAllBytes(), HttpHeadersUtils.copyEndToEnd(response.getHeaders()), response.getStatusCode()));
	}

	private boolean isTimeout(Throwable failure) {
		for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
			if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
				return true;
			}
		}

		return false;
	}
}
