package com.hhrcore.api_spring.utils.websocket.proxy.impl;

import java.net.URI;
import java.util.Map;
import com.hhrcore.api_spring.config.RouterCpanelRoutes;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

/**
 * Handshake for a router panel VNC connection
 *
 * @author HattoriHanzo-Ronin
 */
public class RouterCpanelSocketHandshake implements HandshakeInterceptor {

	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Map<String, Object> attributes) {
		if (!(request instanceof ServletServerHttpRequest servlet)) {
			response.setStatusCode(HttpStatus.BAD_REQUEST);
			return false;
		}

		var incoming = servlet.getServletRequest();
		String path = incoming.getRequestURI().substring(incoming.getContextPath().length());
		try {
			String upstreamPath = RouterCpanelRoutes.upstreamPath(path);
			String query = incoming.getQueryString();
			attributes.put(WebSocketProxyHandler.TARGET, URI.create(query == null ? upstreamPath : upstreamPath + "?" + query));
			return true;
		} catch (IllegalArgumentException | ResponseStatusException failure) {
			response.setStatusCode(HttpStatus.NOT_FOUND);
			return false;
		}
	}

	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Exception exception) {
	}
}
