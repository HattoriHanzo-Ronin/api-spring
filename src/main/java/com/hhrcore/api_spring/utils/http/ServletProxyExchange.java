package com.hhrcore.api_spring.utils.http;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.records.utils.http.ProxyRequest;
import com.hhrcore.api_spring.records.utils.http.ProxyResponse;
import com.hhrcore.api_spring.utils.HttpHeadersUtils;
import com.hhrcore.api_spring.utils.ProxyCredentialsUtils;
import com.hhrcore.api_spring.utils.error.ApiCommunicationException;
import com.hhrcore.api_spring.utils.http.request.ProxyResponseWriter;
import com.hhrcore.api_spring.utils.http.sse.ServletEventStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.server.ResponseStatusException;

/**
 * Servlet input and output for an upstream HTTP exchange
 *
 * @author HattoriHanzo-Ronin
 */
public final class ServletProxyExchange {

	private static final List<String> FORWARDED_HEADERS = List.of(HttpHeaders.ACCEPT, HttpHeaders.ACCEPT_LANGUAGE,
			HttpHeaders.CONTENT_TYPE, HttpHeaders.CONTENT_ENCODING, HttpHeaders.RANGE, HttpHeaders.IF_RANGE,
			HttpHeaders.IF_NONE_MATCH, HttpHeaders.IF_MATCH, HttpHeaders.IF_MODIFIED_SINCE, HttpHeaders.IF_UNMODIFIED_SINCE);

	private ServletProxyExchange() {
	}

	/**
	 * Bridges servlet input and output to a resource facade operation
	 *
	 * @param request Incoming servlet request
	 * @param response Client response
	 * @param operation Resource-specific facade operation
	 * @throws IOException When the request stream cannot be opened
	 */
	public static void forward(HttpServletRequest request, HttpServletResponse response, Consumer<ProxyExchange> operation) throws IOException {
		String path = request.getRequestURI().substring(request.getContextPath().length());
		String authorization = ProxyCredentialsUtils.authorization(request);
		if (authorization == null) {
			response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}

		long length = request.getContentLengthLong();
		InputStream body = length > 0 || request.getHeader(HttpHeaders.TRANSFER_ENCODING) != null
				|| (length < 0 && request.getContentType() != null) ? request.getInputStream() : null;
		HttpMethod method = HttpMethod.valueOf(request.getMethod());
		ProxyRequest upstream = new ProxyRequest(method, path, request.getQueryString(), ServletProxyExchange.headers(request, authorization), body, length);
		ServletProxyExchange.exchange(upstream, response, operation, result -> ServletProxyExchange.writeResponse(result, response, method));
	}

	/**
	 * Forwards a public resource whose authentication is owned by the upstream service
	 *
	 * @param request Incoming servlet request
	 * @param response Client response
	 * @param path Encoded upstream path
	 * @param operation Resource-specific facade operation
	 */
	public static void forwardPublic(HttpServletRequest request, HttpServletResponse response, String path, Consumer<ProxyExchange> operation) {
		ProxyRequest upstream = ServletProxyExchange.publicRequest(request, path);
		ServletProxyExchange.exchange(upstream, response, operation, result -> ServletProxyExchange.writeResponse(result, response, upstream.method()));
	}

	/**
	 * Forwards server-sent events and flushes data as it arrives
	 *
	 * @param request Incoming servlet request
	 * @param response Client response
	 * @param path Encoded upstream path
	 * @param operation Resource-specific facade operation
	 * @return Asynchronous servlet operation without a response deadline
	 */
	public static WebAsyncTask<Void> forwardEvents(HttpServletRequest request, HttpServletResponse response, String path, Consumer<ProxyExchange> operation) {
		ProxyRequest upstream = ServletProxyExchange.publicRequest(request, path);
		AtomicBoolean disconnected = new AtomicBoolean();
		AtomicReference<InputStream> input = new AtomicReference<>();
		WebAsyncTask<Void> task = new WebAsyncTask<>(0L, () -> {
			ServletProxyExchange.exchange(upstream, response, operation, result -> {
				if (!result.status().is2xxSuccessful() || !MediaType.TEXT_EVENT_STREAM.isCompatibleWith(result.headers().getContentType())) {
					ServletProxyExchange.writeResponse(result, response, upstream.method());
					return;
				}

				InputStream body = result.body();
				input.set(body);
				if (disconnected.get()) {
					ServletProxyExchange.close(input);
					return;
				}

				try {
					ServletProxyExchange.writeHeaders(result, response);
					ServletEventStream.relay(body, response, disconnected);
				} finally {
					input.compareAndSet(body, null);
				}
			});
			return null;
		});
		task.onError(() -> {
			disconnected.set(true);
			ServletProxyExchange.close(input);
			return null;
		});
		task.onCompletion(() -> {
			disconnected.set(true);
			ServletProxyExchange.close(input);
		});
		return task;
	}

	private static ProxyRequest publicRequest(HttpServletRequest request, String path) {
		return new ProxyRequest(HttpMethod.valueOf(request.getMethod()), path, request.getQueryString(), ServletProxyExchange.headers(request, null), null, 0);
	}

	private static void close(AtomicReference<InputStream> input) {
		InputStream stream = input.getAndSet(null);
		if (stream != null) {
			try {
				stream.close();
			} catch (IOException ignored) {
			}
		}
	}

	private static void exchange(ProxyRequest upstream, HttpServletResponse response, Consumer<ProxyExchange> operation, ProxyResponseWriter writer) {
		try {
			operation.accept(new ProxyExchange(upstream, writer));
		} catch (UncheckedIOException failure) {
			if (response.isCommitted()) {
				throw failure;
			}

			response.reset();
			throw new ApiCommunicationException(false, failure.getCause());
		}
	}

	private static HttpHeaders headers(HttpServletRequest request, String authorization) {
		HttpHeaders incoming = new HttpHeaders();
		for (String name : ServletProxyExchange.FORWARDED_HEADERS) {
			List<String> values = Collections.list(request.getHeaders(name));
			if (!values.isEmpty()) {
				incoming.put(name, values);
			}
		}

		incoming.put(HttpHeaders.CONNECTION, Collections.list(request.getHeaders(HttpHeaders.CONNECTION)));
		HttpHeaders headers = HttpHeadersUtils.copyEndToEnd(incoming);
		if (authorization != null) {
			headers.set(HttpHeaders.AUTHORIZATION, authorization);
		}

		return headers;
	}

	private static void writeResponse(ProxyResponse upstream, HttpServletResponse response, HttpMethod method) throws IOException {
		ServletProxyExchange.writeHeaders(upstream, response);
		if (!HttpMethod.HEAD.equals(method) && upstream.status().value() != 204 && upstream.status().value() != 304) {
			long transferred = upstream.body().transferTo(response.getOutputStream());
			long expected = upstream.headers().getContentLength();
			if (expected >= 0 && transferred != expected) {
				throw new EOFException("Upstream response ended before its declared length");
			}
		}
	}

	private static void writeHeaders(ProxyResponse upstream, HttpServletResponse response) {
		response.setStatus(upstream.status().value());
		upstream.headers().forEach((name, values) -> {
			if (!name.regionMatches(true, 0, "Access-Control-", 0, "Access-Control-".length())) {
				values.forEach(value -> response.addHeader(name, value));
			}
		});
	}
}
