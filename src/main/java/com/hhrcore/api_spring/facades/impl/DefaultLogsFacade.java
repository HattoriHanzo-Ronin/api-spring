package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.LogsFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.LogsService;
import org.springframework.stereotype.Component;

/**
 * Logs facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultLogsFacade implements LogsFacade {

	private final LogsService delegate;

	public DefaultLogsFacade(LogsService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void getLogs(ProxyExchange exchange) {
		delegate.getLogs(exchange);
	}
}
