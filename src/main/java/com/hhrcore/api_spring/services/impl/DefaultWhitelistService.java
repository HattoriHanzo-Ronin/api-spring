package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.WhitelistService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * Whitelist service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultWhitelistService implements WhitelistService {

	private final ApiRequestHelper delegate;

	public DefaultWhitelistService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void add(ProxyExchange exchange) {
		delegate.forwardWithoutRequestTimeout(NodeRoutes.WHITELIST_ADD.request(exchange.request()), exchange.writer());
	}

	@Override
	public void remove(ProxyExchange exchange) {
		delegate.forwardWithoutRequestTimeout(NodeRoutes.WHITELIST_REMOVE.request(exchange.request()), exchange.writer());
	}
}
