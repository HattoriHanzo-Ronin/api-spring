package com.hhrcore.api_spring.facades;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * SocketSessions facade contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface SocketSessionsFacade {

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
