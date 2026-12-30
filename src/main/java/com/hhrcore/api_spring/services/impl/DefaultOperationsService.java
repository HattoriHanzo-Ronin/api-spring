package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.OperationsService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * Operations service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultOperationsService implements OperationsService {

	private final ApiRequestHelper delegate;

	public DefaultOperationsService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void listDevices(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.OPERATIONS_LIST_DEVICES.request(exchange.request()), exchange.writer());
	}

	@Override
	public void listFailedDevices(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.OPERATIONS_LIST_FAILED_DEVICES.request(exchange.request()), exchange.writer());
	}

	@Override
	public void listFtp(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.OPERATIONS_LIST_FTP.request(exchange.request()), exchange.writer());
	}

	@Override
	public void resolveDeviceItem(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.OPERATIONS_RESOLVE_DEVICE_ITEM.request(exchange.request()), exchange.writer());
	}
}
