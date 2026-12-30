package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.UsersService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * Users service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultUsersService implements UsersService {

	private final ApiRequestHelper delegate;

	public DefaultUsersService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void list(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.USERS_LIST.request(exchange.request()), exchange.writer());
	}

	@Override
	public void get(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.USERS_GET.request(exchange.request()), exchange.writer());
	}

	@Override
	public void create(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.USERS_CREATE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void update(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.USERS_UPDATE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void changePassword(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.USERS_CHANGE_PASSWORD.request(exchange.request()), exchange.writer());
	}

	@Override
	public void delete(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.USERS_DELETE.request(exchange.request()), exchange.writer());
	}
}
