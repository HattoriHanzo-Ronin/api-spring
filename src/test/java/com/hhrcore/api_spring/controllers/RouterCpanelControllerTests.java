package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import com.hhrcore.api_spring.ApiSpringApplication;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.websocket.server.WsSci;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.mock.env.MockEnvironment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RouterCpanelControllerTests {

	private static final String QUERY = "token=abc%2Bdef%2Fghi";
	private static final String LOADING = "data: {\"loading\":true}\n\n";
	private static final String LOADED = "data: {\"loading\":false}\n\n";

	private final CountDownLatch finishStatus = new CountDownLatch(1);
	private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
	private Tomcat panel;
	private ConfigurableApplicationContext gateway;
	private int gatewayPort;

	@BeforeAll
	void start(@TempDir Path directory) throws Exception {
		panel = new Tomcat();
		panel.setBaseDir(directory.resolve("panel").toString());
		panel.setPort(0);
		panel.getConnector().setProperty("address", "127.0.0.1");
		Context context = panel.addContext("", directory.toString());
		context.addServletContainerInitializer(new WsSci(), Set.of(PanelSocket.class));
		Tomcat.addServlet(context, "panel", new PanelHttp());
		context.addServletMappingDecoded("/", "panel");
		panel.start();

		SpringApplication application = new SpringApplication(ApiSpringApplication.class);
		application.setEnvironment(new MockEnvironment()
				.withProperty("NODE_API_URL", "http://127.0.0.1:19091")
				.withProperty("ROUTER_CPANEL_URL", "http://127.0.0.1:" + panel.getConnector().getLocalPort())
				.withProperty("NODE_API_CONNECT_TIMEOUT", "2s").withProperty("NODE_API_REQUEST_TIMEOUT", "700ms")
				.withProperty("SERVER_PORT", "0").withProperty("LOG_LEVEL", "INFO").withProperty("APP_LOG_LEVEL", "INFO")
				.withProperty("LOG_DIRECTORY", directory.resolve("logs").toString()).withProperty("LOG_RETENTION_DAYS", "14")
				.withProperty("AUTH_ALLOWED_ORIGINS", "https://app.example.test,https://panel.example.test")
				.withProperty("AUTH_ACCESS_COOKIE_MAX_AGE", "15m").withProperty("AUTH_REFRESH_COOKIE_MAX_AGE", "7d"));
		gateway = application.run();
		gatewayPort = ((WebServerApplicationContext) gateway).getWebServer().getPort();
	}

	@AfterAll
	void stop() throws Exception {
		finishStatus.countDown();
		if (gateway != null) {
			gateway.close();
		}

		client.close();
		if (panel != null) {
			panel.stop();
			panel.destroy();
		}
	}

	@Test
	void forwardsViewerAndNoVncResourcesAndPreservesStaticMetadata() throws Exception {
		String query = "path=%2Fvnc%2Fsession%2Fsocket%3Ftoken%3Da%252Bb";
		for (String path : new String[] {"/viewer/", "/router-cpanel/", "/router-cpanel/viewer/"}) {
			var viewer = client.send(request(path + "?" + query).GET().build(), HttpResponse.BodyHandlers.ofString());
			assertThat(viewer.statusCode()).isEqualTo(200);
			assertThat(viewer.body()).isEqualTo(query);
			assertThat(viewer.headers().firstValue("Content-Type")).hasValue("text/html;charset=UTF-8");
		}

		for (String path : new String[] {"/viewer/viewer.js", "/router-cpanel/viewer.js", "/noVNC/core/rfb.js", "/router-cpanel/noVNC/core/rfb.js"}) {
			var asset = client.send(request(path).method("HEAD", HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
			assertThat(asset.statusCode()).isEqualTo(200);
			assertThat(asset.headers().firstValue("Content-Type")).hasValue("application/javascript");
			assertThat(asset.headers().firstValue("ETag")).hasValue("\"asset-v1\"");
			assertThat(asset.body()).isEmpty();
		}

		var unchanged = client.send(request("/router-cpanel/noVNC/core/rfb.js").header("If-None-Match", "\"asset-v1\"").GET().build(), HttpResponse.BodyHandlers.ofString());
		assertThat(unchanged.statusCode()).isEqualTo(304);
		assertThat(unchanged.body()).isEmpty();
		var entry = client.send(request("/router-cpanel?" + query).GET().build(), HttpResponse.BodyHandlers.discarding());
		assertThat(entry.statusCode()).isEqualTo(308);
		assertThat(entry.headers().firstValue("Location")).hasValue("/router-cpanel/?" + query);
	}

	@Test
	void isolatesInternalRoutesAndRelaysInteraction() throws Exception {
		for (String path : new String[] {"/sessions", "/router-cpanel/sessions", "/router-cpanel/sessions/demo/navigation"}) {
			var internal = client.send(request(path).POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.discarding());
			assertThat(internal.statusCode()).isEqualTo(404);
		}

		var interaction = client.send(request("/router-cpanel/vnc/session/interaction?" + RouterCpanelControllerTests.QUERY)
				.header("Authorization", "Bearer node-token").header("Cookie", "node-session=secret")
				.POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
		assertThat(interaction.statusCode()).isEqualTo(204);
		assertThat(interaction.body()).isEmpty();
		var invalid = client.send(request("/vnc/session/status?token=invalid").GET().build(), HttpResponse.BodyHandlers.ofString());
		assertThat(invalid.statusCode()).isEqualTo(401);
		assertThat(invalid.body()).contains("ROUTER_SESSION_INVALID");
		var head = client.send(request("/vnc/session/status").method("HEAD", HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.discarding());
		assertThat(head.statusCode()).isEqualTo(405);
		assertThat(head.headers().firstValue("Allow")).hasValue("GET");
	}

	@Test
	void streamsStatusBeforeUpstreamFinishesAndKeepsIdleStreamOpen() throws Exception {
		var status = client.sendAsync(request("/router-cpanel/vnc/session/status?" + RouterCpanelControllerTests.QUERY).GET().build(),
				HttpResponse.BodyHandlers.ofInputStream()).get(4, TimeUnit.SECONDS);
		try (var stream = status.body()) {
			assertThat(status.statusCode()).isEqualTo(200);
			assertThat(status.headers().firstValue("Content-Type")).hasValue("text/event-stream");
			assertThat(new String(stream.readNBytes(RouterCpanelControllerTests.LOADING.length()), StandardCharsets.UTF_8))
					.isEqualTo(RouterCpanelControllerTests.LOADING);
			Thread.sleep(Duration.ofMillis(900));
			finishStatus.countDown();
			assertThat(new String(stream.readAllBytes(), StandardCharsets.UTF_8)).isEqualTo(RouterCpanelControllerTests.LOADED);
		} finally {
			finishStatus.countDown();
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {"/vnc/session/socket", "/router-cpanel/vnc/session/socket"})
	void forwardsLargeBinaryMessagesAndPreservesVncClose(String path) throws Exception {
		BinaryProbe probe = new BinaryProbe();
		WebSocket socket = client.newWebSocketBuilder().buildAsync(URI.create("ws://127.0.0.1:" + gatewayPort + path
				+ "?" + RouterCpanelControllerTests.QUERY), probe).get(5, TimeUnit.SECONDS);
		try {
			byte[] expected = new byte[20000];
			expected[0] = (byte) 0xff;
			expected[expected.length - 1] = 20;
			socket.sendBinary(ByteBuffer.wrap(expected), true).get(5, TimeUnit.SECONDS);
			assertThat(probe.data.get(5, TimeUnit.SECONDS)).isEqualTo(expected);
			assertThat(probe.closed.get(5, TimeUnit.SECONDS)).isEqualTo("1011 Conexión VNC cerrada");
		} finally {
			socket.abort();
		}
	}

	@Test
	void preservesInvalidVncSessionClose() throws Exception {
		BinaryProbe probe = new BinaryProbe();
		WebSocket socket = client.newWebSocketBuilder().buildAsync(URI.create("ws://127.0.0.1:" + gatewayPort + "/vnc/session/socket?token=invalid"),
				probe).get(5, TimeUnit.SECONDS);
		try {
			assertThat(probe.closed.get(5, TimeUnit.SECONDS)).isEqualTo("1008 Sesión no válida");
		} finally {
			socket.abort();
		}
	}

	@Test
	void acceptsThePublicHttpsOriginForwardedByTheProxy() throws Exception {
		BinaryProbe probe = new BinaryProbe();
		WebSocket socket = client.newWebSocketBuilder()
				.header("Origin", "https://127.0.0.1")
				.header("X-Forwarded-Proto", "https").header("X-Forwarded-Port", "443")
				.buildAsync(URI.create("ws://127.0.0.1:" + gatewayPort + "/vnc/session/socket?token=invalid"), probe)
				.get(5, TimeUnit.SECONDS);
		try {
			assertThat(probe.closed.get(5, TimeUnit.SECONDS)).isEqualTo("1008 Sesión no válida");
		} finally {
			socket.abort();
		}
	}

	@Test
	void rejectsAnUnrelatedOriginEvenWhenTheProxyForwardsHttps() {
		var rejected = assertThrows(ExecutionException.class, () -> client.newWebSocketBuilder()
				.header("Origin", "https://other.example.test")
				.header("X-Forwarded-Proto", "https").header("X-Forwarded-Port", "443")
				.buildAsync(URI.create("ws://127.0.0.1:" + gatewayPort + "/vnc/session/socket?token=invalid"), new BinaryProbe())
				.get(5, TimeUnit.SECONDS));
		assertThat(rejected.getCause()).isInstanceOfSatisfying(WebSocketHandshakeException.class,
				exception -> assertThat(exception.getResponse().statusCode()).isEqualTo(403));
	}

	@Test
	void acceptsAnAllowedPanelOriginWithoutForwardedHeaders() throws Exception {
		BinaryProbe probe = new BinaryProbe();
		WebSocket socket = client.newWebSocketBuilder().header("Origin", "https://panel.example.test")
				.buildAsync(URI.create("ws://127.0.0.1:" + gatewayPort + "/router-cpanel/vnc/session/socket?token=invalid"), probe)
				.get(5, TimeUnit.SECONDS);
		try {
			assertThat(probe.closed.get(5, TimeUnit.SECONDS)).isEqualTo("1008 Sesión no válida");
		} finally {
			socket.abort();
		}
	}

	private HttpRequest.Builder request(String path) {
		return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + gatewayPort + path)).timeout(Duration.ofSeconds(4));
	}

	private final class PanelHttp extends HttpServlet {

		@Override
		protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
			String path = request.getRequestURI();
			if ("/viewer/".equals(path)) {
				response.setContentType("text/html;charset=UTF-8");
				response.getWriter().write(request.getQueryString());
				return;
			}

			if (path.endsWith(".js")) {
				response.setContentType("application/javascript");
				response.setHeader("ETag", "\"asset-v1\"");
				if ("\"asset-v1\"".equals(request.getHeader("If-None-Match"))) {
					response.setStatus(304);
					return;
				}

				response.setContentLength(3);
				if (!"HEAD".equals(request.getMethod())) {
					response.getWriter().write("js;");
				}
				return;
			}

			if (!RouterCpanelControllerTests.QUERY.equals(request.getQueryString())) {
				response.setStatus(401);
				response.setContentType("application/json");
				response.getWriter().write("{\"code\":\"ROUTER_SESSION_INVALID\"}");
				return;
			}

			if ("/vnc/session/interaction".equals(path)) {
				boolean accepted = "POST".equals(request.getMethod()) && request.getHeader("Authorization") == null && request.getHeader("Cookie") == null;
				response.setStatus(accepted ? 204 : 400);
				return;
			}

			if (!"/vnc/session/status".equals(path)) {
				response.setStatus(404);
				return;
			}

			response.setContentType("text/event-stream");
			response.setHeader("Cache-Control", "no-cache");
			response.getOutputStream().write(RouterCpanelControllerTests.LOADING.getBytes(StandardCharsets.UTF_8));
			response.flushBuffer();
			try {
				if (finishStatus.await(5, TimeUnit.SECONDS)) {
					response.getOutputStream().write(RouterCpanelControllerTests.LOADED.getBytes(StandardCharsets.UTF_8));
				}
			} catch (InterruptedException error) {
				Thread.currentThread().interrupt();
			}
		}
	}

	@ServerEndpoint("/vnc/{id}/socket")
	public static class PanelSocket {

		@OnOpen
		public void open(Session session) throws IOException {
			session.setMaxBinaryMessageBufferSize(65536);
			if (!RouterCpanelControllerTests.QUERY.equals(session.getQueryString())) {
				session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Sesión no válida"));
			}
		}

		@OnMessage
		public void echo(Session session, ByteBuffer message) throws IOException {
			session.getBasicRemote().sendBinary(message);
			session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Conexión VNC cerrada"));
		}
	}

	private static final class BinaryProbe implements WebSocket.Listener {

		private final java.io.ByteArrayOutputStream received = new java.io.ByteArrayOutputStream();
		private final CompletableFuture<byte[]> data = new CompletableFuture<>();
		private final CompletableFuture<String> closed = new CompletableFuture<>();

		@Override
		public void onOpen(WebSocket socket) {
			socket.request(1);
		}

		@Override
		public CompletionStage<?> onBinary(WebSocket socket, ByteBuffer bytes, boolean last) {
			byte[] fragment = new byte[bytes.remaining()];
			bytes.get(fragment);
			received.writeBytes(fragment);
			if (last) {
				data.complete(received.toByteArray());
			}

			socket.request(1);
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public CompletionStage<?> onClose(WebSocket socket, int code, String reason) {
			closed.complete(code + " " + reason);
			return CompletableFuture.completedFuture(null);
		}
	}
}
