package com.hhrcore.api_spring.facades;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Router panel facade contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface RouterCpanelFacade {

	/**
	 * Returns a viewer HTML or JavaScript resource
	 *
	 * @param exchange Upstream request and response destination
	 */
	void viewerResource(ProxyExchange exchange);

	/**
	 * Returns a noVNC module or static resource
	 *
	 * @param exchange Upstream request and response destination
	 */
	void noVncResource(ProxyExchange exchange);

	/**
	 * Streams changes to the router page loading state
	 *
	 * @param exchange Upstream request and response destination
	 */
	void status(ProxyExchange exchange);

	/**
	 * Signals user interaction to observe subsequent router page loading
	 *
	 * @param exchange Upstream request and response destination
	 */
	void interaction(ProxyExchange exchange);
}
