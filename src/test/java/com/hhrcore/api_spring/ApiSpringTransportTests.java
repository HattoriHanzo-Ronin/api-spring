package com.hhrcore.api_spring;

import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import com.hhrcore.api_spring.utils.error.ApiCommunicationException;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import com.hhrcore.api_spring.records.utils.http.ProxyRequest;
import com.hhrcore.api_spring.config.NodeApiProperties;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import static org.assertj.core.api.Assertions.*;

class ApiSpringTransportTests {

	@Test
	void composedTransportSendsHttpRequestsWithoutAnUpgrade() throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/auth/refresh", exchange -> {
			try (exchange) {
				if (exchange.getRequestHeaders().containsKey("Upgrade")) {
					return;
				}

				exchange.sendResponseHeaders(204, -1);
			}
		});
		server.start();
		try {
			var params = new ApiRequestParams<>(HttpMethod.POST, "/auth/refresh", null, null, null, "{}", ParameterizedTypeReference.forType(Void.class));
			var response = helper(server, Duration.ofSeconds(2)).request(params);
			assertThat(response.getStatusCode().value()).isEqualTo(204);
		} finally {
			server.stop(0);
		}
	}

	@Test
	void composedTransportDoesNotFollowRedirects() throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/items", exchange -> {
			exchange.getResponseHeaders().set("Location", "http://outside.invalid/secret");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		server.start();
		try {
			var response = helper(server, Duration.ofSeconds(2)).request(params(Void.class));
			assertThat(response.getStatusCode().value()).isEqualTo(302);
			assertThat(response.getHeaders().getFirst("Location")).isEqualTo("http://outside.invalid/secret");
		} finally {
			server.stop(0);
		}
	}

	@Test
	void composedTransportEnforcesRequestTimeout() throws Exception {
		CountDownLatch release = new CountDownLatch(1);
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/items", exchange -> {
			try {
				release.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException exception) {
				Thread.currentThread().interrupt();
			} finally {
				exchange.close();
			}
		});
		server.start();
		try {
			ApiRequestHelper helper = helper(server, Duration.ofMillis(100));
			assertThatThrownBy(() -> helper.request(params(String.class))).isInstanceOfSatisfying(ApiCommunicationException.class, exception -> assertThat(exception.isTimeout()).isTrue());
		} finally {
			release.countDown();
			server.stop(0);
		}
	}

	@Test
	void completesFileTransferAfterOrdinaryRequestTimeout() throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		String path = "/ftp/downloads/d/entries";
		server.createContext(path, exchange -> {
			try (exchange) {
				exchange.sendResponseHeaders(200, 2);
				exchange.getResponseBody().write(1);
				exchange.getResponseBody().flush();
				try {
					Thread.sleep(Duration.ofMillis(400));
				} catch (InterruptedException exception) {
					Thread.currentThread().interrupt();
					return;
				}

				exchange.getResponseBody().write(2);
			}
		});
		server.start();
		try {
			ApiRequestHelper helper = helper(server, Duration.ofMillis(100));
			ProxyRequest request = new ProxyRequest(HttpMethod.GET, path, null, HttpHeaders.EMPTY, null, -1);
			ByteArrayOutputStream body = new ByteArrayOutputStream();
			helper.forwardWithoutRequestTimeout(request, response -> {
				assertThat(response.status().value()).isEqualTo(200);
				response.body().transferTo(body);
			});
			assertThat(body.toByteArray()).containsExactly(1, 2);
		} finally {
			server.stop(0);
		}
	}

	private ApiRequestHelper helper(HttpServer server, Duration timeout) {
		return ApiSpringApplication.apiRequestHelper(new NodeApiProperties(URI.create("http://127.0.0.1:" + server.getAddress().getPort()), Duration.ofSeconds(1), timeout));
	}

	private <T> ApiRequestParams<T> params(Class<T> responseType) {
		return new ApiRequestParams<>(HttpMethod.GET, "/items", null, null, null, null, ParameterizedTypeReference.forType(responseType));
	}
}
