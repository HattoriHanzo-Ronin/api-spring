package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Whitelist service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface WhitelistService {

	/**
	 * Proxies the add operation
	 *
	 * @param exchange Request and response destination
	 */
	void add(ProxyExchange exchange);

	/**
	 * Proxies the remove operation
	 *
	 * @param exchange Request and response destination
	 */
	void remove(ProxyExchange exchange);
}
