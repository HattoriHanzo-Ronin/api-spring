package com.hhrcore.api_spring.facades;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Whitelist facade contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface WhitelistFacade {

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
