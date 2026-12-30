package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.DevicesService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * Devices service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultDevicesService implements DevicesService {

	private final ApiRequestHelper delegate;

	public DefaultDevicesService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void list(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_LIST.request(exchange.request()), exchange.writer());
	}

	@Override
	public void listAllowed(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_LIST_ALLOWED.request(exchange.request()), exchange.writer());
	}

	@Override
	public void listNotAllowed(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_LIST_NOT_ALLOWED.request(exchange.request()), exchange.writer());
	}

	@Override
	public void create(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_CREATE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void createRouterPanel(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_CREATE_ROUTER_PANEL.request(exchange.request()), exchange.writer());
	}

	@Override
	public void navigateRouterPanel(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_NAVIGATE_ROUTER_PANEL.request(exchange.request()), exchange.writer());
	}

	@Override
	public void update(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_UPDATE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void delete(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_DELETE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void closeRouterPanel(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.DEVICES_CLOSE_ROUTER_PANEL.request(exchange.request()), exchange.writer());
	}
}
