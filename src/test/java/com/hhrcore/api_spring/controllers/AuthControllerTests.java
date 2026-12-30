package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import com.hhrcore.api_spring.ApiSpringApplication;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.Filter;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.SpringApplication;
import org.springframework.http.HttpMethod;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.ConfigurableWebApplicationContext;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AuthControllerTests {

	private static final String ORIGIN = "https://app.example.test";
	private static final String LOCAL_ORIGIN = "https://localhost:5173";
	private static final String FILES_ORIGIN = "https://files.example.test";
	private static final String LOGIN = """
			{"username":"example","password":"example-password"}""";

	@TempDir
	static Path logDirectory;

	private final LinkedBlockingQueue<UpstreamRequest> requests = new LinkedBlockingQueue<>();
	private final java.util.concurrent.CountDownLatch releaseDownload = new java.util.concurrent.CountDownLatch(1);
	private HttpServer upstream;
	private ConfigurableWebApplicationContext context;
	private MockMvc mvc;

	@BeforeAll
	void start() throws IOException {
		upstream = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		upstream.createContext("/", this::respond);
		upstream.start();
		SpringApplication application = new SpringApplication(ApiSpringApplication.class);
		application.setEnvironment(new MockEnvironment()
				.withProperty("NODE_API_URL", "http://127.0.0.1:" + upstream.getAddress().getPort())
				.withProperty("ROUTER_CPANEL_URL", "http://127.0.0.1:19091")
				.withProperty("NODE_API_CONNECT_TIMEOUT", "2s").withProperty("NODE_API_REQUEST_TIMEOUT", "2s")
				.withProperty("SERVER_PORT", "0").withProperty("LOG_LEVEL", "INFO").withProperty("APP_LOG_LEVEL", "INFO")
				.withProperty("LOG_DIRECTORY", logDirectory.toString()).withProperty("LOG_RETENTION_DAYS", "14")
				.withProperty("AUTH_ALLOWED_ORIGINS", String.join(",", AuthControllerTests.LOCAL_ORIGIN, AuthControllerTests.ORIGIN, AuthControllerTests.FILES_ORIGIN))
				.withProperty("AUTH_ACCESS_COOKIE_MAX_AGE", "15m").withProperty("AUTH_REFRESH_COOKIE_MAX_AGE", "7d"));
		context = (ConfigurableWebApplicationContext) application.run();
		mvc = MockMvcBuilders.webAppContextSetup(context)
				.addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
	}

	@AfterAll
	void stop() {
		if (context != null) {
			context.close();
		}

		if (upstream != null) {
			upstream.stop(0);
		}
	}

	@BeforeEach
	void resetRequests() {
		requests.clear();
	}

	@Test
	void forwardsNativeLoginRefreshAndRevocation() throws Exception {
		mvc.perform(post("/auth").contentType("application/json").content(AuthControllerTests.LOGIN))
				.andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").value("access-one"))
				.andExpect(jsonPath("$.user.roles[0]").value("ADMIN")).andExpect(jsonPath("$.user.scope[0]").value("FTP"));
		assertThat(requests.remove()).isEqualTo(new UpstreamRequest("POST", "/auth", null, AuthControllerTests.LOGIN));

		mvc.perform(post("/auth/refresh").contentType("application/json").content("{\"refreshToken\":\"refresh-one\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.refreshToken").value("refresh-two"));
		assertThat(requests.remove()).isEqualTo(new UpstreamRequest("POST", "/auth/refresh", null, "{\"refreshToken\":\"refresh-one\"}"));

		mvc.perform(delete("/auth").header("Authorization", "Bearer access-two").contentType("application/json")
				.content("{\"refreshToken\":\"refresh-two\"}")).andExpect(status().isNoContent());
		assertThat(requests.remove()).isEqualTo(new UpstreamRequest("DELETE", "/auth", "Bearer access-two", "{\"refreshToken\":\"refresh-two\"}"));
	}

	@Test
	void letsNodeRejectCredentialsAndTokensAndPreservesItsErrors() throws Exception {
		mvc.perform(post("/auth").contentType("application/json").content("{\"username\":\"example\",\"password\":\"wrong\"}"))
				.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Credenciales incorrectas"))
				.andExpect(jsonPath("$.details.field").value("password"));
		mvc.perform(post("/auth/refresh").contentType("application/json").content("{\"refreshToken\":\"invalid\"}"))
				.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
		mvc.perform(delete("/auth").header("Authorization", "Bearer expired").contentType("application/json")
				.content("{\"refreshToken\":\"refresh-one\"}"))
				.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Token caducado"));
		assertThat(requests).hasSize(3);
	}

	@Test
	void protectsLogoutAndRestrictsCredentialedCors() throws Exception {
		mvc.perform(post("/unknown")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ROUTE_NOT_FOUND"));
		mvc.perform(delete("/auth").cookie(new Cookie("__Host-api-access", "access-one")))
				.andExpect(status().isUnauthorized()).andExpect(header().string("WWW-Authenticate", "Bearer"));
		mvc.perform(post("/auth/web").header("Origin", AuthControllerTests.ORIGIN).contentType("application/json").content(AuthControllerTests.LOGIN))
				.andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
		mvc.perform(get("/auth/web/csrf").header("Origin", "https://other.example.test"))
				.andExpect(status().isForbidden()).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
		for (String origin : List.of(AuthControllerTests.LOCAL_ORIGIN, AuthControllerTests.ORIGIN, AuthControllerTests.FILES_ORIGIN)) {
			mvc.perform(options("/auth/web").header("Origin", origin)
					.header("Access-Control-Request-Method", "POST").header("Access-Control-Request-Headers", "X-XSRF-TOKEN, Content-Type"))
					.andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", origin))
					.andExpect(header().string("Access-Control-Allow-Credentials", "true"));
		}


		assertThat(requests).isEmpty();
	}

	@Test
	void createsRotatesAndClearsWebCookiesUsingCsrf() throws Exception {
		MvcResult csrfResult = mvc.perform(get("/auth/web/csrf").secure(true).header("Origin", AuthControllerTests.ORIGIN))
				.andExpect(status().isOk()).andExpect(cookie().httpOnly("__Host-api-csrf", true))
				.andExpect(header().string("Cache-Control", "no-store")).andReturn();
		Cookie csrf = csrfResult.getResponse().getCookie("__Host-api-csrf");
		String token = new ObjectMapper().readTree(csrfResult.getResponse().getContentAsString()).path("token").asString();

		mvc.perform(delete("/auth/web").secure(true).cookie(csrf).header("X-XSRF-TOKEN", token))
				.andExpect(status().isUnauthorized());
		MvcResult login = mvc.perform(post("/auth/web").secure(true).cookie(csrf).header("X-XSRF-TOKEN", token)
				.contentType("application/json").content(AuthControllerTests.LOGIN))
				.andExpect(status().isOk()).andExpect(jsonPath("$.user.username").value("example"))
				.andExpect(jsonPath("$.accessToken").doesNotExist()).andExpect(jsonPath("$.refreshToken").doesNotExist())
				.andExpect(cookie().secure("__Host-api-access", true)).andExpect(cookie().httpOnly("__Host-api-access", true))
				.andExpect(cookie().path("__Host-api-refresh", "/")).andExpect(cookie().maxAge("__Host-api-access", 900))
				.andExpect(cookie().maxAge("__Host-api-refresh", 604800)).andReturn();

		Cookie refresh = login.getResponse().getCookie("__Host-api-refresh");
		MvcResult rotated = mvc.perform(post("/auth/web/refresh").secure(true).cookie(csrf, refresh).header("X-XSRF-TOKEN", token))
				.andExpect(status().isOk()).andExpect(cookie().value("__Host-api-refresh", "refresh-two"))
				.andExpect(cookie().value("__Host-api-access", "access-two")).andReturn();

		mvc.perform(delete("/auth/web").secure(true).header("X-XSRF-TOKEN", token)
				.cookie(csrf, rotated.getResponse().getCookie("__Host-api-access"), rotated.getResponse().getCookie("__Host-api-refresh")))
				.andExpect(status().isNoContent()).andExpect(cookie().maxAge("__Host-api-access", 0))
				.andExpect(cookie().maxAge("__Host-api-refresh", 0)).andExpect(cookie().maxAge("__Host-api-csrf", 0));
		assertThat(requests).containsExactly(
				new UpstreamRequest("POST", "/auth", null, AuthControllerTests.LOGIN),
				new UpstreamRequest("POST", "/auth/refresh", null, "{\"refreshToken\":\"refresh-one\"}"),
				new UpstreamRequest("DELETE", "/auth", "Bearer access-two", "{\"refreshToken\":\"refresh-two\"}"));
	}

	@ParameterizedTest
	@CsvSource({
			"GET,/users", "GET,/users/u", "POST,/users", "PUT,/users", "PATCH,/users", "DELETE,/users/u", "PUT,/users/password", "PATCH,/users/password",
			"GET,/devices", "GET,/devices/allowed/r", "GET,/devices/notallowed/r", "POST,/devices", "PUT,/devices", "PATCH,/devices", "DELETE,/devices/d",
			"POST,/devices/r/cpanel", "POST,/devices/cpanel/s/navigation", "DELETE,/devices/cpanel/s", "POST,/whitelist/r", "DELETE,/whitelist/r",
			"GET,/ftp", "GET,/ftp/thumbnail/n", "POST,/ftp/mkdir", "POST,/ftp/rename", "POST,/ftp/copy", "POST,/ftp/move", "DELETE,/ftp",
			"POST,/ftp/uploads", "PUT,/ftp/uploads/u/entries", "POST,/ftp/uploads/u/complete", "DELETE,/ftp/uploads/u",
			"POST,/ftp/downloads", "GET,/ftp/downloads/d/entries", "DELETE,/ftp/downloads/d",
			"GET,/operations/devices", "GET,/operations/devices/failed", "GET,/operations/ftp",
			"PUT,/operations/devices/o/items/i", "PATCH,/operations/devices/o/items/i", "GET,/api/logs",
			"POST,/socket-sessions", "POST,/socket-sessions/s/refresh", "DELETE,/socket-sessions/s"
	})
	void forwardsPublicResourcePaths(String method, String path) throws Exception {
		mvc.perform(request(HttpMethod.valueOf(method), path).header("Authorization", "Bearer native"))
				.andExpect(status().isOk()).andExpect(header().string("Data-Version", "test-version")).andExpect(jsonPath("$.upstream").value(true));
		assertThat(requests.remove()).isEqualTo(new UpstreamRequest(method, path, "Bearer native", ""));
	}

	@Test
	void forwardsEncodedResourcesMultipartRangesAndConditionalHeaders() throws Exception {
		String path = "/ftp/thumbnail/foto%20%C3%B1%25.webp";
		String query = "dir=%2Fpruebas%2B+espacio&tags=a&tags=b";
		mvc.perform(get(java.net.URI.create(path + "?" + query)).header("Authorization", "Bearer native"))
				.andExpect(status().isOk());
		assertThat(requests.remove().path()).isEqualTo(path + "?" + query);

		byte[] body = ("--chunk\r\nContent-Disposition: form-data; name=\"file\"; filename=\"data\"\r\n"
				+ "Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8);
		byte[] multipart = java.util.Arrays.copyOf(body, body.length + 20);
		multipart[body.length] = (byte) 0xff;
		byte[] ending = "\r\n--chunk--\r\n".getBytes(StandardCharsets.UTF_8);
		System.arraycopy(ending, 0, multipart, multipart.length - ending.length, ending.length);
		mvc.perform(put("/ftp/uploads/u/entries").header("Authorization", "Bearer native")
				.contentType("multipart/form-data; boundary=chunk").content(multipart))
				.andExpect(status().isOk()).andExpect(jsonPath("$.received").value(java.util.Base64.getEncoder().encodeToString(multipart)))
				.andExpect(jsonPath("$.contentType").value("multipart/form-data; boundary=chunk"));

		mvc.perform(get("/ftp/downloads/d/entries").header("Authorization", "Bearer native").header("Range", "bytes=1-3"))
				.andExpect(status().isPartialContent()).andExpect(header().string("Content-Range", "bytes 1-3/8"))
				.andExpect(header().string("Content-Disposition", "attachment; filename=data"))
				.andExpect(content().bytes(new byte[] {1, (byte) 0xff, 3}));
		mvc.perform(get("/api/logs").header("Authorization", "Bearer native").header("If-None-Match", "\"v1\""))
				.andExpect(status().isNotModified()).andExpect(header().string("ETag", "\"v1\"")).andExpect(content().bytes(new byte[0]));
	}

	@ParameterizedTest
	@CsvSource({"POST", "DELETE"})
	void forwardsWhitelistResultAfterOrdinaryRequestTimeout(String method) throws Exception {
		String path = "/whitelist/slow-router";
		String entry = """
				{"id":"device-1","mac":"00:11:22:33:44:55"}""";
		mvc.perform(request(HttpMethod.valueOf(method), path).header("Authorization", "Bearer native")
				.contentType("application/json").content(entry))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value("device-1"))
				.andExpect(jsonPath("$.mac").value("00:11:22:33:44:55"));
		assertThat(requests.remove()).isEqualTo(new UpstreamRequest(method, path, "Bearer native", entry));
	}

	@Test
	void restrictsInternalRoutesAndRequiresCsrfForCookieMutations() throws Exception {
		mvc.perform(get("/ftp/media/private").header("Authorization", "Bearer native")).andExpect(status().isNotFound());
		mvc.perform(get("/devices/unknown/method")).andExpect(status().isNotFound());
		mvc.perform(patch("/devices/d")).andExpect(status().isNotFound())
				.andExpect(header().doesNotExist("Allow")).andExpect(jsonPath("$.code").value("ROUTE_NOT_FOUND"));
		mvc.perform(get("/users")).andExpect(status().isUnauthorized());
		mvc.perform(delete("/ftp").cookie(new Cookie("__Host-api-access", "browser"))).andExpect(status().isForbidden());
		assertThat(requests).isEmpty();

		MvcResult csrfResult = mvc.perform(get("/auth/web/csrf").secure(true)).andExpect(status().isOk()).andReturn();
		Cookie csrf = csrfResult.getResponse().getCookie("__Host-api-csrf");
		String token = new ObjectMapper().readTree(csrfResult.getResponse().getContentAsString()).path("token").asString();
		mvc.perform(delete("/ftp").secure(true).cookie(csrf, new Cookie("__Host-api-access", "browser"))
				.header("X-XSRF-TOKEN", token).contentType("application/json").content("{\"names\":[\"file\"]}"))
				.andExpect(status().isOk());
		assertThat(requests.remove()).isEqualTo(new UpstreamRequest("DELETE", "/ftp", "Bearer browser", "{\"names\":[\"file\"]}"));
		mvc.perform(get("/users").header("Authorization", "Bearer denied"))
				.andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACL_PERMISSION_DENIED"));
	}

	@Test
	void streamsBeforeUpstreamFinishesAndKeepsInterruptedDownloadTruncated() throws Exception {
		int port = ((org.springframework.boot.web.server.context.WebServerApplicationContext) context).getWebServer().getPort();
		try (var client = java.net.http.HttpClient.newHttpClient()) {
			var request = java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://127.0.0.1:" + port + "/ftp/downloads/stream/entries"))
					.header("Authorization", "Bearer native").build();
			var result = client.sendAsync(request, java.net.http.HttpResponse.BodyHandlers.ofInputStream()).get(4, java.util.concurrent.TimeUnit.SECONDS);
			try (var input = result.body()) {
				assertThat(result.statusCode()).isEqualTo(200);
				assertThat(result.headers().firstValueAsLong("Content-Length").orElseThrow()).isEqualTo(131072);
				assertThat(input.readNBytes(64)).containsOnly((byte) 7);
				assertThat(releaseDownload.getCount()).isEqualTo(1);
				releaseDownload.countDown();
				org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(java.time.Duration.ofSeconds(6), () -> {
					org.assertj.core.api.Assertions.assertThatIOException().isThrownBy(input::readAllBytes);
				});
			}
		} finally {
			releaseDownload.countDown();
		}
	}

	private void respond(HttpExchange exchange) throws IOException {
		try (exchange) {
			String method = exchange.getRequestMethod();
			String path = exchange.getRequestURI().getPath();
			String authorization = exchange.getRequestHeaders().getFirst("Authorization");
			byte[] requestBytes = exchange.getRequestBody().readAllBytes();
			String body = new String(requestBytes, StandardCharsets.UTF_8);
			requests.add(new UpstreamRequest(method, exchange.getRequestURI().toASCIIString(), authorization, body));
			if (!path.startsWith("/auth")) {
				respondResource(exchange, requestBytes);
				return;
			}

			if ("Bearer expired".equals(authorization)) {
				send(exchange, 401, "{\"code\":\"INVALID_TOKEN\",\"message\":\"Token caducado\"}");
				return;
			}

			if ("DELETE".equals(method)) {
				exchange.sendResponseHeaders(204, -1);
				return;
			}

			if (body.contains("wrong")) {
				send(exchange, 401, "{\"code\":\"INVALID_CREDENTIALS\",\"message\":\"Credenciales incorrectas\",\"details\":{\"field\":\"password\"}}");
				return;
			}

			if (body.contains("invalid")) {
				send(exchange, 401, "{\"code\":\"INVALID_TOKEN\",\"message\":\"Token no válido\"}");
				return;
			}

			String suffix = path.endsWith("/refresh") ? "two" : "one";
			send(exchange, 200, """
					{"user":{"id":"user-1","username":"example","roles":["ADMIN"],"scope":["FTP"]},
					"accessToken":"access-%s","refreshToken":"refresh-%s"}""".formatted(suffix, suffix));
		}
	}

	private void respondResource(HttpExchange exchange, byte[] requestBytes) throws IOException {
		if (exchange.getRequestURI().getPath().equals("/whitelist/slow-router")) {
			try {
				Thread.sleep(Duration.ofMillis(2200));
			} catch (InterruptedException exception) {
				Thread.currentThread().interrupt();
				return;
			}

			send(exchange, 200, new String(requestBytes, StandardCharsets.UTF_8));
			return;
		}


		if (exchange.getRequestURI().getPath().equals("/ftp/downloads/stream/entries")) {
			byte[] firstChunk = new byte[65536];
			java.util.Arrays.fill(firstChunk, (byte) 7);
			exchange.getResponseHeaders().set("Content-Type", "application/octet-stream");
			exchange.sendResponseHeaders(200, 131072);
			exchange.getResponseBody().write(firstChunk);
			exchange.getResponseBody().flush();
			try {
				releaseDownload.await(5, java.util.concurrent.TimeUnit.SECONDS);
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
			}
			return;
		}


		String range = exchange.getRequestHeaders().getFirst("Range");
		String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
		exchange.getResponseHeaders().set("Data-Version", "test-version");
		if ("Bearer denied".equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
			send(exchange, 403, "{\"code\":\"ACL_PERMISSION_DENIED\",\"message\":\"Acceso denegado\"}");
			return;
		}

		if ("bytes=1-3".equals(range)) {
			exchange.getResponseHeaders().set("Content-Range", "bytes 1-3/8");
			exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=data");
			exchange.getResponseHeaders().set("Content-Type", "application/octet-stream");
			exchange.sendResponseHeaders(206, 3);
			exchange.getResponseBody().write(new byte[] {1, (byte) 0xff, 3});
			return;
		}

		if ("\"v1\"".equals(exchange.getRequestHeaders().getFirst("If-None-Match"))) {
			exchange.getResponseHeaders().set("ETag", "\"v1\"");
			exchange.sendResponseHeaders(304, -1);
			return;
		}

		if (contentType != null && contentType.startsWith("multipart/")) {
			var output = tools.jackson.databind.node.JsonNodeFactory.instance.objectNode()
					.put("received", java.util.Base64.getEncoder().encodeToString(requestBytes)).put("contentType", contentType);
			send(exchange, 200, output.toString());
			return;
		}

		send(exchange, 200, "{\"upstream\":true}");
	}

	private void send(HttpExchange exchange, int status, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
		exchange.sendResponseHeaders(status, bytes.length);
		exchange.getResponseBody().write(bytes);
	}

	private record UpstreamRequest(String method, String path, String authorization, String body) {
	}
}
