package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.WhitelistFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.WhitelistService;
import org.springframework.stereotype.Component;

/**
 * Whitelist facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultWhitelistFacade implements WhitelistFacade {

	private final WhitelistService delegate;

	public DefaultWhitelistFacade(WhitelistService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void add(ProxyExchange exchange) {
		delegate.add(exchange);
	}

	@Override
	public void remove(ProxyExchange exchange) {
		delegate.remove(exchange);
	}
}
