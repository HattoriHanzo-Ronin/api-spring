package com.hhrcore.api_spring.utils.websocket.proxy.impl;

import java.net.URI;
import java.util.Map;
import java.util.regex.Pattern;
import com.hhrcore.api_spring.utils.ProxyCredentialsUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Handshake for public event sockets
 *
 * @author HattoriHanzo-Ronin
 */
public class EventSocketHandshake implements HandshakeInterceptor {

	static final String ACCESS_TOKEN = "events.access";
	private static final Pattern SESSION_PATTERN = Pattern.compile("[0-9a-fA-F-]{36}");
	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Map<String, Object> attributes) {
		String path = request.getURI().getPath();
		String sessionId = path.substring(path.lastIndexOf('/') + 1);
		if (!EventSocketHandshake.SESSION_PATTERN.matcher(sessionId).matches()) {
			response.setStatusCode(HttpStatus.NOT_FOUND);
			return false;
		}

		attributes.put(WebSocketProxyHandler.TARGET, URI.create("/events/" + sessionId));
		if (request instanceof ServletServerHttpRequest servlet) {
			String token = ProxyCredentialsUtils.cookieToken(servlet.getServletRequest().getCookies());
			if (token != null) {
				attributes.put(EventSocketHandshake.ACCESS_TOKEN, token);
			}
		}

		return true;
	}

	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Exception exception) {
	}

	static String subscription(String message, String cookieToken) {
		if (cookieToken == null) {
			return message;
		}

		try {
			if (EventSocketHandshake.MAPPER.readTree(message) instanceof ObjectNode subscription && !subscription.has("accessToken")) {
				subscription.put("accessToken", cookieToken);
				return EventSocketHandshake.MAPPER.writeValueAsString(subscription);
			}
		} catch (JacksonException invalidMessage) {
			return message;
		}

		return message;
	}
}
