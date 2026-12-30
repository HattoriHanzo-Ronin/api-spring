package com.hhrcore.api_spring.facades.impl;

import com.hhrcore.api_spring.facades.FtpFacade;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.services.FtpService;
import org.springframework.stereotype.Component;

/**
 * Ftp facade
 *
 * @author HattoriHanzo-Ronin
 */
@Component
public class DefaultFtpFacade implements FtpFacade {

	private final FtpService delegate;

	public DefaultFtpFacade(FtpService delegate) {
		this.delegate = delegate;
	}

	@Override
	public void list(ProxyExchange exchange) {
		delegate.list(exchange);
	}

	@Override
	public void thumbnail(ProxyExchange exchange) {
		delegate.thumbnail(exchange);
	}

	@Override
	public void downloadEntry(ProxyExchange exchange) {
		delegate.downloadEntry(exchange);
	}

	@Override
	public void makeDirectory(ProxyExchange exchange) {
		delegate.makeDirectory(exchange);
	}

	@Override
	public void rename(ProxyExchange exchange) {
		delegate.rename(exchange);
	}

	@Override
	public void copy(ProxyExchange exchange) {
		delegate.copy(exchange);
	}

	@Override
	public void move(ProxyExchange exchange) {
		delegate.move(exchange);
	}

	@Override
	public void createUpload(ProxyExchange exchange) {
		delegate.createUpload(exchange);
	}

	@Override
	public void completeUpload(ProxyExchange exchange) {
		delegate.completeUpload(exchange);
	}

	@Override
	public void createDownload(ProxyExchange exchange) {
		delegate.createDownload(exchange);
	}

	@Override
	public void uploadEntry(ProxyExchange exchange) {
		delegate.uploadEntry(exchange);
	}

	@Override
	public void delete(ProxyExchange exchange) {
		delegate.delete(exchange);
	}

	@Override
	public void cancelUpload(ProxyExchange exchange) {
		delegate.cancelUpload(exchange);
	}

	@Override
	public void cancelDownload(ProxyExchange exchange) {
		delegate.cancelDownload(exchange);
	}
}
