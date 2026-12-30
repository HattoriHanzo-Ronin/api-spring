package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.UsersFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.UsersService;
import org.springframework.stereotype.Component;

/**
 * Users facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultUsersFacade implements UsersFacade {

	private final UsersService delegate;

	public DefaultUsersFacade(UsersService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void list(ProxyExchange exchange) {
		delegate.list(exchange);
	}

	@Override
	public void get(ProxyExchange exchange) {
		delegate.get(exchange);
	}

	@Override
	public void create(ProxyExchange exchange) {
		delegate.create(exchange);
	}

	@Override
	public void update(ProxyExchange exchange) {
		delegate.update(exchange);
	}

	@Override
	public void changePassword(ProxyExchange exchange) {
		delegate.changePassword(exchange);
	}

	@Override
	public void delete(ProxyExchange exchange) {
		delegate.delete(exchange);
	}
}
