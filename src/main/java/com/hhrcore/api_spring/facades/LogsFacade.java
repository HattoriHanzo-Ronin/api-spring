package com.hhrcore.api_spring.facades;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Logs facade contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface LogsFacade {

	/**
	 * Proxies the get logs operation
	 *
	 * @param exchange Request and response destination
	 */
	void getLogs(ProxyExchange exchange);
}
