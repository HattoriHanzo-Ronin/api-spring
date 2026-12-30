package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * SocketSessions service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface SocketSessionsService {

	/**
	 * Proxies the create operation
	 *
	 * @param exchange Request and response destination
	 */
	void create(ProxyExchange exchange);

	/**
	 * Proxies the refresh operation
	 *
	 * @param exchange Request and response destination
	 */
	void refresh(ProxyExchange exchange);

	/**
	 * Proxies the close operation
	 *
	 * @param exchange Request and response destination
	 */
	void close(ProxyExchange exchange);
}
