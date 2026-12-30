package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.RouterCpanelFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.RouterCpanelService;
import org.springframework.stereotype.Service;

/**
 * Router panel operations
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultRouterCpanelFacade implements RouterCpanelFacade {

	private final RouterCpanelService service;

	public DefaultRouterCpanelFacade(RouterCpanelService service) {
		this.service = service;
	}

	@Override
	public void viewerResource(ProxyExchange exchange) {
		service.viewerResource(exchange);
	}

	@Override
	public void noVncResource(ProxyExchange exchange) {
		service.noVncResource(exchange);
	}

	@Override
	public void status(ProxyExchange exchange) {
		service.status(exchange);
	}

	@Override
	public void interaction(ProxyExchange exchange) {
		service.interaction(exchange);
	}
}
