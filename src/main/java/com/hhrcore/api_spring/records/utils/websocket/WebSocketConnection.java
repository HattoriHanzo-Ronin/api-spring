package com.hhrcore.api_spring.records.utils.websocket;

import java.net.URI;
import java.net.http.WebSocket;

/**
 * Target and listener for an internal WebSocket connection
 *
 * @author HattoriHanzo-Ronin
 */
public record WebSocketConnection(URI target, WebSocket.Listener listener) {
}
