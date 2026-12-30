package com.hhrcore.api_spring.utils.websocket;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import com.hhrcore.api_spring.ApiSpringApplication;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.apache.catalina.Context;
import org.apache.catalina.servlets.DefaultServlet;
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

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EventsSocketProxyTests {

	@TempDir
	static Path directory;

	private Tomcat node;
	private ConfigurableApplicationContext gateway;
	private int gatewayPort;

	@BeforeAll
	void start() throws Exception {
		node = new Tomcat();
		node.setBaseDir(directory.resolve("tomcat").toString());
		node.setPort(0);
		node.getConnector().setProperty("address", "127.0.0.1");
		Context context = node.addContext("", directory.toString());
		context.addServletContainerInitializer(new WsSci(), Set.of(UpstreamEvents.class));
		Tomcat.addServlet(context, "default", new DefaultServlet());
		context.addServletMappingDecoded("/", "default");
		node.start();

		SpringApplication application = new SpringApplication(ApiSpringApplication.class);
		application.setEnvironment(new MockEnvironment()
				.withProperty("NODE_API_URL", "http://127.0.0.1:" + node.getConnector().getLocalPort())
				.withProperty("ROUTER_CPANEL_URL", "http://127.0.0.1:19091")
				.withProperty("NODE_API_CONNECT_TIMEOUT", "2s").withProperty("NODE_API_REQUEST_TIMEOUT", "2s")
				.withProperty("SERVER_PORT", "0").withProperty("LOG_LEVEL", "INFO").withProperty("APP_LOG_LEVEL", "INFO")
				.withProperty("LOG_DIRECTORY", directory.resolve("logs").toString()).withProperty("LOG_RETENTION_DAYS", "14")
				.withProperty("AUTH_ALLOWED_ORIGINS", "https://app.example.test,https://localhost:5173,https://files.example.test")
				.withProperty("AUTH_ACCESS_COOKIE_MAX_AGE", "15m").withProperty("AUTH_REFRESH_COOKIE_MAX_AGE", "7d"));
		gateway = application.run();
		gatewayPort = ((WebServerApplicationContext) gateway).getWebServer().getPort();
	}

	@AfterAll
	void stop() throws Exception {
		if (gateway != null) {
			gateway.close();
		}

		if (node != null) {
			node.stop();
			node.destroy();
		}
	}

	@Test
	void forwardsNativeSubscriptionAndNodePolicyClose() throws Exception {
		String id = UUID.randomUUID().toString();
		Probe probe = new Probe();
		WebSocket socket = connect(id, null, null, probe);
		try {
			String subscribe = "{\"accessToken\":\"native\",\"entities\":[\"ftp\"]}";
			socket.sendText(subscribe, true).get(5, TimeUnit.SECONDS);
			assertThat(UpstreamEvents.MESSAGES.poll(5, TimeUnit.SECONDS)).isEqualTo(id + " " + subscribe);
			assertThat(probe.messages.poll(5, TimeUnit.SECONDS)).isEqualTo("{\"entity\":\"ftp\",\"version\":\"7\"}");
			socket.sendText("invalid", true).get(5, TimeUnit.SECONDS);
			assertThat(probe.messages.poll(5, TimeUnit.SECONDS)).isEqualTo("{\"code\":\"INVALID_TOKEN\",\"message\":\"Token no válido\"}");
			assertThat(probe.close.get(5, TimeUnit.SECONDS)).isEqualTo(1008);
		} finally {
			socket.abort();
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {"https://app.example.test", "https://localhost:5173", "https://files.example.test"})
	void addsBrowserCookieCredentialAndClosesUpstreamWhenClientDisconnects(String origin) throws Exception {
		String id = UUID.randomUUID().toString();
		Probe probe = new Probe();
		WebSocket socket = connect(id, "__Host-api-access=browser", origin, probe);
		try {
			socket.sendText("{\"entities\":[\"ftp\"]}", true).get(5, TimeUnit.SECONDS);
			assertThat(UpstreamEvents.MESSAGES.poll(5, TimeUnit.SECONDS))
					.isEqualTo(id + " {\"entities\":[\"ftp\"],\"accessToken\":\"browser\"}");
			assertThat(probe.messages.poll(5, TimeUnit.SECONDS)).isEqualTo("{\"entity\":\"ftp\",\"version\":\"7\"}");
			socket.sendClose(1000, "").get(5, TimeUnit.SECONDS);
			assertThat(UpstreamEvents.CLOSED.poll(5, TimeUnit.SECONDS)).isEqualTo(id);
		} finally {
			socket.abort();
		}
	}

	private WebSocket connect(String id, String cookies, String origin, Probe probe) throws Exception {
		UpstreamEvents.MESSAGES.clear();
		UpstreamEvents.CLOSED.clear();
		WebSocket.Builder builder = HttpClient.newHttpClient().newWebSocketBuilder();
		if (cookies != null) {
			builder.header("Cookie", cookies);
			builder.header("Origin", origin);
		}

		return builder.buildAsync(URI.create("ws://127.0.0.1:" + gatewayPort + "/events/" + id), probe).get(5, TimeUnit.SECONDS);
	}

	@ServerEndpoint("/events/{id}")
	public static class UpstreamEvents {

		private static final LinkedBlockingQueue<String> MESSAGES = new LinkedBlockingQueue<>();
		private static final LinkedBlockingQueue<String> CLOSED = new LinkedBlockingQueue<>();

		@OnMessage
		public void receive(String payload, Session session, @PathParam("id") String id) throws Exception {
			if ("invalid".equals(payload)) {
				session.getBasicRemote().sendText("{\"code\":\"INVALID_TOKEN\",\"message\":\"Token no válido\"}");
				session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Invalid subscription"));
				return;
			}

			UpstreamEvents.MESSAGES.add(id + " " + payload);
			session.getBasicRemote().sendText("{\"entity\":\"ftp\",\"version\":\"7\"}");
		}

		@OnClose
		public void disconnect(Session session, @PathParam("id") String id) {
			UpstreamEvents.CLOSED.add(id);
		}
	}

	private static final class Probe implements WebSocket.Listener {

		private final LinkedBlockingQueue<String> messages = new LinkedBlockingQueue<>();
		private final CompletableFuture<Integer> close = new CompletableFuture<>();
		private final StringBuilder received = new StringBuilder();

		@Override
		public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
			received.append(data);
			if (last) {
				messages.add(received.toString());
				received.setLength(0);
			}

			socket.request(1);
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public CompletionStage<?> onClose(WebSocket socket, int code, String reason) {
			close.complete(code);
			return CompletableFuture.completedFuture(null);
		}
	}
}
