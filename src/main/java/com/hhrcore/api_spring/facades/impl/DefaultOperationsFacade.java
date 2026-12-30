package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.OperationsFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.OperationsService;
import org.springframework.stereotype.Component;

/**
 * Operations facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultOperationsFacade implements OperationsFacade {

	private final OperationsService delegate;

	public DefaultOperationsFacade(OperationsService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void listDevices(ProxyExchange exchange) {
		delegate.listDevices(exchange);
	}

	@Override
	public void listFailedDevices(ProxyExchange exchange) {
		delegate.listFailedDevices(exchange);
	}

	@Override
	public void listFtp(ProxyExchange exchange) {
		delegate.listFtp(exchange);
	}

	@Override
	public void resolveDeviceItem(ProxyExchange exchange) {
		delegate.resolveDeviceItem(exchange);
	}
}
