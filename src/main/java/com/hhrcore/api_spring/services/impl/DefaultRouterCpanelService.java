package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.RouterCpanelService;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Requests to the router panel service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultRouterCpanelService implements RouterCpanelService {

	private final ApiRequestHelper requests;

	public DefaultRouterCpanelService(@Qualifier("routerCpanelRequestHelper") ApiRequestHelper requests) {
		this.requests = requests;
	}

	@Override
	public void viewerResource(ProxyExchange exchange) {
		requests.forward(exchange.request(), exchange.writer());
	}

	@Override
	public void noVncResource(ProxyExchange exchange) {
		requests.forward(exchange.request(), exchange.writer());
	}

	@Override
	public void status(ProxyExchange exchange) {
		requests.forwardWithoutRequestTimeout(exchange.request(), exchange.writer());
	}

	@Override
	public void interaction(ProxyExchange exchange) {
		requests.forward(exchange.request(), exchange.writer());
	}
}
