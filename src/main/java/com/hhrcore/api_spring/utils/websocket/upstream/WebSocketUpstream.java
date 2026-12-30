package com.hhrcore.api_spring.utils.websocket.upstream;

import java.net.http.WebSocket;
import java.util.concurrent.CompletableFuture;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketConnection;

/**
 * Connection to an internal WebSocket service
 *
 * @author HattoriHanzo-Ronin
 */
public interface WebSocketUpstream {

	/**
	 * Connects to an internal WebSocket endpoint
	 *
	 * @param connection Encoded relative target URI and WebSocket listener
	 * @return Future for the upstream WebSocket
	 */
	CompletableFuture<WebSocket> connect(WebSocketConnection connection);
}
