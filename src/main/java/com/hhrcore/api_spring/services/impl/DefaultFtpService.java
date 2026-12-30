package com.hhrcore.api_spring.services.impl;

import com.hhrcore.api_spring.config.NodeRoutes;
import com.hhrcore.api_spring.services.FtpService;
import com.hhrcore.api_spring.records.proxy.ProxyExchange;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import org.springframework.stereotype.Service;

/**
 * Ftp service
 *
 * @author HattoriHanzo-Ronin
 */
@Service
public class DefaultFtpService implements FtpService {

	private final ApiRequestHelper delegate;

	public DefaultFtpService(ApiRequestHelper delegate) {
		this.delegate = delegate;
	}

	@Override
	public void list(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_LIST.request(exchange.request()), exchange.writer());
	}

	@Override
	public void thumbnail(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_THUMBNAIL.request(exchange.request()), exchange.writer());
	}

	@Override
	public void downloadEntry(ProxyExchange exchange) {
		delegate.forwardWithoutRequestTimeout(NodeRoutes.FTP_DOWNLOAD_ENTRY.request(exchange.request()), exchange.writer());
	}

	@Override
	public void makeDirectory(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_MAKE_DIRECTORY.request(exchange.request()), exchange.writer());
	}

	@Override
	public void rename(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_RENAME.request(exchange.request()), exchange.writer());
	}

	@Override
	public void copy(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_COPY.request(exchange.request()), exchange.writer());
	}

	@Override
	public void move(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_MOVE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void createUpload(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_CREATE_UPLOAD.request(exchange.request()), exchange.writer());
	}

	@Override
	public void completeUpload(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_COMPLETE_UPLOAD.request(exchange.request()), exchange.writer());
	}

	@Override
	public void createDownload(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_CREATE_DOWNLOAD.request(exchange.request()), exchange.writer());
	}

	@Override
	public void uploadEntry(ProxyExchange exchange) {
		delegate.forwardWithoutRequestTimeout(NodeRoutes.FTP_UPLOAD_ENTRY.request(exchange.request()), exchange.writer());
	}

	@Override
	public void delete(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_DELETE.request(exchange.request()), exchange.writer());
	}

	@Override
	public void cancelUpload(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_CANCEL_UPLOAD.request(exchange.request()), exchange.writer());
	}

	@Override
	public void cancelDownload(ProxyExchange exchange) {
		delegate.forward(NodeRoutes.FTP_CANCEL_DOWNLOAD.request(exchange.request()), exchange.writer());
	}
}
