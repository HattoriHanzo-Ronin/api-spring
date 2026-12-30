package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Logs service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface LogsService {

	/**
	 * Proxies the get logs operation
	 *
	 * @param exchange Request and response destination
	 */
	void getLogs(ProxyExchange exchange);
}
