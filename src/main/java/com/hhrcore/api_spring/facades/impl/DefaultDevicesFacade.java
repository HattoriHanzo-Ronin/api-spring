package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.DevicesFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.DevicesService;
import org.springframework.stereotype.Component;

/**
 * Devices facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultDevicesFacade implements DevicesFacade {

	private final DevicesService delegate;

	public DefaultDevicesFacade(DevicesService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void list(ProxyExchange exchange) {
		delegate.list(exchange);
	}

	@Override
	public void listAllowed(ProxyExchange exchange) {
		delegate.listAllowed(exchange);
	}

	@Override
	public void listNotAllowed(ProxyExchange exchange) {
		delegate.listNotAllowed(exchange);
	}

	@Override
	public void create(ProxyExchange exchange) {
		delegate.create(exchange);
	}

	@Override
	public void createRouterPanel(ProxyExchange exchange) {
		delegate.createRouterPanel(exchange);
	}

	@Override
	public void navigateRouterPanel(ProxyExchange exchange) {
		delegate.navigateRouterPanel(exchange);
	}

	@Override
	public void update(ProxyExchange exchange) {
		delegate.update(exchange);
	}

	@Override
	public void delete(ProxyExchange exchange) {
		delegate.delete(exchange);
	}

	@Override
	public void closeRouterPanel(ProxyExchange exchange) {
		delegate.closeRouterPanel(exchange);
	}
}
