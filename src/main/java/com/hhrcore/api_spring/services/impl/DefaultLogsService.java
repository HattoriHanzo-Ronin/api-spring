package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.LogsService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * Logs service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultLogsService implements LogsService {

	private final ApiRequestHelper delegate;

	public DefaultLogsService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void getLogs(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.LOGS_GET_LOGS.request(exchange.request()), exchange.writer());
	}
}
