package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.SocketSessionsFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.SocketSessionsService;
import org.springframework.stereotype.Component;

/**
 * SocketSessions facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultSocketSessionsFacade implements SocketSessionsFacade {

	private final SocketSessionsService delegate;

	public DefaultSocketSessionsFacade(SocketSessionsService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void create(ProxyExchange exchange) {
		delegate.create(exchange);
	}

	@Override
	public void refresh(ProxyExchange exchange) {
		delegate.refresh(exchange);
	}

	@Override
	public void close(ProxyExchange exchange) {
		delegate.close(exchange);
	}
}
