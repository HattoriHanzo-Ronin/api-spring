package com.hhrcore.api_spring.utils.websocket.proxy.impl;

import java.io.IOException;
import java.net.URI;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketConnection;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketProxyDependencies;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PingMessage;
import org.springframework.web.socket.PongMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

/**
 * Bidirectional WebSocket proxy
 *
 * @author HattoriHanzo-Ronin
 */
public class WebSocketProxyHandler extends AbstractWebSocketHandler {

	static final String TARGET = "proxy.target";

	private final WebSocketProxyDependencies dependencies;
	private final Map<String, Bridge> bridges = new ConcurrentHashMap<>();

	public WebSocketProxyHandler(WebSocketProxyDependencies dependencies) {
		this.dependencies = dependencies;
	}

	@Override
	public boolean supportsPartialMessages() {
		return dependencies.partialMessages();
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) {
		URI target = (URI) session.getAttributes().remove(WebSocketProxyHandler.TARGET);
		Bridge bridge = new Bridge(session);
		bridges.put(session.getId(), bridge);
		bridge.connect(dependencies.upstream().connect(new WebSocketConnection(target, bridge)));
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) {
		Bridge bridge = bridges.get(session.getId());
		if (bridge != null) {
			bridge.sendText(message.getPayload(), message.isLast());
		}
	}

	@Override
	protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) {
		Bridge bridge = bridges.get(session.getId());
		if (bridge != null) {
			bridge.sendBinary(message.getPayload(), message.isLast());
		}
	}

	@Override
	protected void handlePongMessage(WebSocketSession session, PongMessage message) {
		Bridge bridge = bridges.get(session.getId());
		if (bridge != null) {
			bridge.pong(message.getPayload());
		}
	}

	@Override
	public void handleTransportError(WebSocketSession session, Throwable exception) {
		Bridge bridge = bridges.remove(session.getId());
		if (bridge != null) {
			bridge.fail();
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		Bridge bridge = bridges.remove(session.getId());
		if (bridge != null) {
			bridge.closeUpstream(status);
		}
	}

	private static final class Bridge implements WebSocket.Listener {

		private final WebSocketSession downstream;
		private final CompletableFuture<WebSocket> connection = new CompletableFuture<>();
		private boolean firstMessage = true;
		private byte[] expectedPong;
		private boolean closed;

		private Bridge(WebSocketSession downstream) {
			this.downstream = downstream;
		}

		private void connect(CompletableFuture<WebSocket> handshake) {
			handshake.whenComplete((socket, error) -> {
				if (error == null) {
					connection.complete(socket);
					return;
				}

				connection.completeExceptionally(error);
				fail();
			});
		}

		private void sendText(String message, boolean last) {
			String payload = message;
			if (firstMessage) {
				firstMessage = false;
				String token = (String) downstream.getAttributes().remove(EventSocketHandshake.ACCESS_TOKEN);
				payload = EventSocketHandshake.subscription(message, token);
			}

			try {
				connection.join().sendText(payload, last).join();
			} catch (RuntimeException error) {
				fail();
			}
		}

		private void sendBinary(ByteBuffer message, boolean last) {
			firstMessage = false;
			downstream.getAttributes().remove(EventSocketHandshake.ACCESS_TOKEN);
			try {
				connection.join().sendBinary(message, last).join();
			} catch (RuntimeException error) {
				fail();
			}
		}

		@Override
		public void onOpen(WebSocket socket) {
			socket.request(1);
		}

		@Override
		public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
			try {
				synchronized (downstream) {
					if (downstream.isOpen()) {
						downstream.sendMessage(new TextMessage(data, last));
					}
				}
				socket.request(1);
			} catch (IOException | RuntimeException error) {
				fail();
			}
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public CompletionStage<?> onBinary(WebSocket socket, ByteBuffer data, boolean last) {
			try {
				synchronized (downstream) {
					if (downstream.isOpen()) {
						downstream.sendMessage(new BinaryMessage(data, last));
					}
				}
				socket.request(1);
			} catch (IOException | RuntimeException error) {
				fail();
			}
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public CompletionStage<?> onPing(WebSocket socket, ByteBuffer data) {
			try {
				synchronized (downstream) {
					if (expectedPong != null || !downstream.isOpen()) {
						fail();
						return CompletableFuture.completedFuture(null);
					}

					expectedPong = new byte[data.remaining()];
					data.duplicate().get(expectedPong);
					downstream.sendMessage(new PingMessage(ByteBuffer.wrap(expectedPong)));
				}
				socket.request(1);
			} catch (IOException | RuntimeException error) {
				fail();
			}
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public CompletionStage<?> onPong(WebSocket socket, ByteBuffer data) {
			socket.request(1);
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public CompletionStage<?> onClose(WebSocket socket, int code, String reason) {
			CloseStatus status = switch (code) {
				case 1005 -> CloseStatus.NORMAL;
				case 1006, 1015 -> CloseStatus.SERVER_ERROR;
				default -> new CloseStatus(code, reason);
			};
			closeDownstream(status);
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public void onError(WebSocket socket, Throwable error) {
			fail();
		}

		private void pong(ByteBuffer payload) {
			synchronized (downstream) {
				if (expectedPong != null && ByteBuffer.wrap(expectedPong).equals(payload)) {
					expectedPong = null;
				}
			}
		}

		private void closeUpstream(CloseStatus status) {
			connection.thenAccept(socket -> {
				if (socket.isOutputClosed()) {
					return;
				}

				int code = status.getCode();
				int upstreamCode = code == 1005 || code == 1006 || code == 1015 ? 1000 : code;
				socket.sendClose(upstreamCode, upstreamCode == code && status.getReason() != null ? status.getReason() : "")
						.exceptionally(error -> {
							socket.abort();
							return null;
						});
				CompletableFuture.delayedExecutor(5, TimeUnit.SECONDS).execute(() -> {
					if (!socket.isInputClosed()) {
						socket.abort();
					}
				});
			});
		}

		private void fail() {
			connection.thenAccept(WebSocket::abort);
			closeDownstream(CloseStatus.SERVER_ERROR);
		}

		private void closeDownstream(CloseStatus status) {
			synchronized (downstream) {
				if (closed) {
					return;
				}

				closed = true;
				try {
					if (downstream.isOpen()) {
						downstream.close(status);
					}
				} catch (IOException error) {
					connection.thenAccept(WebSocket::abort);
				}
			}
		}
	}
}
