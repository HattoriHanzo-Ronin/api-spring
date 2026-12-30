package com.hhrcore.api_spring.facades;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Users facade contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface UsersFacade {

	/**
	 * Proxies the list operation
	 *
	 * @param exchange Request and response destination
	 */
	void list(ProxyExchange exchange);

	/**
	 * Proxies the get operation
	 *
	 * @param exchange Request and response destination
	 */
	void get(ProxyExchange exchange);

	/**
	 * Proxies the create operation
	 *
	 * @param exchange Request and response destination
	 */
	void create(ProxyExchange exchange);

	/**
	 * Proxies the update operation
	 *
	 * @param exchange Request and response destination
	 */
	void update(ProxyExchange exchange);

	/**
	 * Proxies the change password operation
	 *
	 * @param exchange Request and response destination
	 */
	void changePassword(ProxyExchange exchange);

	/**
	 * Proxies the delete operation
	 *
	 * @param exchange Request and response destination
	 */
	void delete(ProxyExchange exchange);
}
