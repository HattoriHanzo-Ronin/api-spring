package com.hhrcore.api_spring.utils.http.request.impl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.hhrcore.api_spring.utils.HttpHeadersUtils;
import com.hhrcore.api_spring.utils.error.ApiCommunicationException;
import com.hhrcore.api_spring.utils.error.UpstreamApiException;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import com.hhrcore.api_spring.records.utils.http.ApiRequestClients;
import com.hhrcore.api_spring.records.utils.http.ProxyRequest;
import com.hhrcore.api_spring.records.utils.http.ProxyResponse;
import com.hhrcore.api_spring.utils.http.request.ProxyResponseWriter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.StreamingHttpOutputMessage;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

/**
 * HTTP communication with an internal API
 *
 * @author HattoriHanzo-Ronin
 */
public class RestApiRequestHelper implements ApiRequestHelper {

	private final ApiRequestClients clients;

	public RestApiRequestHelper(ApiRequestClients clients) {
		this.clients = clients;
	}

	@Override
	public <T> ResponseEntity<T> request(ApiRequestParams<T> params) {
		try {
			RestClient.RequestBodySpec outgoing = clients.requests().method(params.method()).uri(builder -> buildUri(builder, params))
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

	@Override
	public void forward(ProxyRequest request, ProxyResponseWriter writer) {
		forward(clients.requests(), request, writer);
	}

	@Override
	public void forwardWithoutRequestTimeout(ProxyRequest request, ProxyResponseWriter writer) {
		forward(clients.withoutRequestTimeout(), request, writer);
	}

	private void forward(RestClient client, ProxyRequest request, ProxyResponseWriter writer) {
		try {
			RestClient.RequestBodySpec outgoing = client.method(request.method()).uri(builder -> proxyUri(builder.build(), request))
					.headers(headers -> headers.addAll(request.headers()));
			if (request.body() != null) {
				if (request.contentLength() >= 0) {
					outgoing.contentLength(request.contentLength());
				}

				outgoing.body((StreamingHttpOutputMessage.Body) output -> request.body().transferTo(output));
			}

			outgoing.exchange((sent, response) -> {
				HttpHeaders headers = HttpHeadersUtils.copyEndToEnd(response.getHeaders());
				long length = response.getHeaders().getContentLength();
				if (length >= 0 && response.getStatusCode().value() != 204) {
					headers.setContentLength(length);
				}

				try {
					writer.write(new ProxyResponse(response.getStatusCode(), headers, response.getBody()));
				} catch (IOException failure) {
					throw new UncheckedIOException(failure);
				}

				return null;
			});
		} catch (RestClientException failure) {
			throw new ApiCommunicationException(isTimeout(failure), failure);
		}
	}

	private URI proxyUri(URI base, ProxyRequest request) {
		if (!request.encodedPath().startsWith("/") || request.encodedPath().startsWith("//")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		try {
			String root = base.toASCIIString().replaceFirst("/$", "");
			String query = request.rawQuery() == null ? "" : "?" + request.rawQuery();
			URI uri = URI.create(root + request.encodedPath() + query);
			if (uri.getRawFragment() != null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
			}

			return uri;
		} catch (IllegalArgumentException failure) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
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
