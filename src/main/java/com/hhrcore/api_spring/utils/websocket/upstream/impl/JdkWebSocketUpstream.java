package com.hhrcore.api_spring.utils.websocket.upstream.impl;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketUpstreamSettings;
import java.util.concurrent.CompletableFuture;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketConnection;
import com.hhrcore.api_spring.utils.websocket.upstream.WebSocketUpstream;

/**
 * JDK WebSocket connection to an internal service
 *
 * @author HattoriHanzo-Ronin
 */
public class JdkWebSocketUpstream implements WebSocketUpstream {

	private final WebSocketUpstreamSettings settings;
	private final HttpClient client;

	public JdkWebSocketUpstream(WebSocketUpstreamSettings settings) {
		this.settings = settings;
		client = HttpClient.newBuilder().connectTimeout(settings.connectTimeout()).followRedirects(HttpClient.Redirect.NEVER).build();
	}

	@Override
	public CompletableFuture<WebSocket> connect(WebSocketConnection connection) {
		URI baseUrl = settings.baseUrl();
		URI target = connection.target();
		String scheme = "https".equalsIgnoreCase(baseUrl.getScheme()) ? "wss" : "ws";
		String base = baseUrl.toASCIIString().replaceFirst("^[^:]+:", scheme + ":").replaceFirst("/$", "");
		URI uri = URI.create(base + target.toASCIIString());
		return client.newWebSocketBuilder().connectTimeout(settings.connectTimeout()).buildAsync(uri, connection.listener());
	}
}
