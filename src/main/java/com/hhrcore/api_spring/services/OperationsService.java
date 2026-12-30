package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Operations service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface OperationsService {

	/**
	 * Proxies the list devices operation
	 *
	 * @param exchange Request and response destination
	 */
	void listDevices(ProxyExchange exchange);

	/**
	 * Proxies the list failed devices operation
	 *
	 * @param exchange Request and response destination
	 */
	void listFailedDevices(ProxyExchange exchange);

	/**
	 * Proxies the list ftp operation
	 *
	 * @param exchange Request and response destination
	 */
	void listFtp(ProxyExchange exchange);

	/**
	 * Proxies the resolve device item operation
	 *
	 * @param exchange Request and response destination
	 */
	void resolveDeviceItem(ProxyExchange exchange);
}
