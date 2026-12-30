package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Devices service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface DevicesService {

	/**
	 * Proxies the list operation
	 *
	 * @param exchange Request and response destination
	 */
	void list(ProxyExchange exchange);

	/**
	 * Proxies the list allowed operation
	 *
	 * @param exchange Request and response destination
	 */
	void listAllowed(ProxyExchange exchange);

	/**
	 * Proxies the list not allowed operation
	 *
	 * @param exchange Request and response destination
	 */
	void listNotAllowed(ProxyExchange exchange);

	/**
	 * Proxies the create operation
	 *
	 * @param exchange Request and response destination
	 */
	void create(ProxyExchange exchange);

	/**
	 * Proxies the create router panel operation
	 *
	 * @param exchange Request and response destination
	 */
	void createRouterPanel(ProxyExchange exchange);

	/**
	 * Proxies the navigate router panel operation
	 *
	 * @param exchange Request and response destination
	 */
	void navigateRouterPanel(ProxyExchange exchange);

	/**
	 * Proxies the update operation
	 *
	 * @param exchange Request and response destination
	 */
	void update(ProxyExchange exchange);

	/**
	 * Proxies the delete operation
	 *
	 * @param exchange Request and response destination
	 */
	void delete(ProxyExchange exchange);

	/**
	 * Proxies the close router panel operation
	 *
	 * @param exchange Request and response destination
	 */
	void closeRouterPanel(ProxyExchange exchange);
}
