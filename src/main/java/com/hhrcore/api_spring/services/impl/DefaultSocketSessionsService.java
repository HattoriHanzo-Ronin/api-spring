package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.SocketSessionsService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * SocketSessions service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultSocketSessionsService implements SocketSessionsService {

	private final ApiRequestHelper delegate;

	public DefaultSocketSessionsService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void create(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.SOCKET_SESSIONS_CREATE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void refresh(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.SOCKET_SESSIONS_REFRESH.request(exchange.request()), exchange.writer());
	}

	@Override
	public void close(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.SOCKET_SESSIONS_CLOSE.request(exchange.request()), exchange.writer());
	}
}
