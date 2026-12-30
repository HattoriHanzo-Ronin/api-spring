package com.hhrcore.api_spring.services;

import com.hhrcore.api_spring.records.proxy.ProxyExchange;

/**
 * Ftp service contract
 *
 * @author HattoriHanzo-Ronin
 */
public interface FtpService {

	/**
	 * Proxies the list operation
	 *
	 * @param exchange Request and response destination
	 */
	void list(ProxyExchange exchange);

	/**
	 * Proxies the thumbnail operation
	 *
	 * @param exchange Request and response destination
	 */
	void thumbnail(ProxyExchange exchange);

	/**
	 * Proxies the download entry operation
	 *
	 * @param exchange Request and response destination
	 */
	void downloadEntry(ProxyExchange exchange);

	/**
	 * Proxies the make directory operation
	 *
	 * @param exchange Request and response destination
	 */
	void makeDirectory(ProxyExchange exchange);

	/**
	 * Proxies the rename operation
	 *
	 * @param exchange Request and response destination
	 */
	void rename(ProxyExchange exchange);

	/**
	 * Proxies the copy operation
	 *
	 * @param exchange Request and response destination
	 */
	void copy(ProxyExchange exchange);

	/**
	 * Proxies the move operation
	 *
	 * @param exchange Request and response destination
	 */
	void move(ProxyExchange exchange);

	/**
	 * Proxies the create upload operation
	 *
	 * @param exchange Request and response destination
	 */
	void createUpload(ProxyExchange exchange);

	/**
	 * Proxies the complete upload operation
	 *
	 * @param exchange Request and response destination
	 */
	void completeUpload(ProxyExchange exchange);

	/**
	 * Proxies the create download operation
	 *
	 * @param exchange Request and response destination
	 */
	void createDownload(ProxyExchange exchange);

	/**
	 * Proxies the upload entry operation
	 *
	 * @param exchange Request and response destination
	 */
	void uploadEntry(ProxyExchange exchange);

	/**
	 * Proxies the delete operation
	 *
	 * @param exchange Request and response destination
	 */
	void delete(ProxyExchange exchange);

	/**
	 * Proxies the cancel upload operation
	 *
	 * @param exchange Request and response destination
	 */
	void cancelUpload(ProxyExchange exchange);

	/**
	 * Proxies the cancel download operation
	 *
	 * @param exchange Request and response destination
	 */
	void cancelDownload(ProxyExchange exchange);
}
