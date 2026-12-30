package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.FtpFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ftp endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class FtpController {

	private final FtpFacade facade;

	public FtpController(FtpFacade facade) {
		this.facade = facade;
	}

	@GetMapping({Paths.FTP_LIST, Paths.FTP_LIST + "/"})
	public void list(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::list);
	}

	@GetMapping({Paths.FTP_THUMBNAIL, Paths.FTP_THUMBNAIL + "/"})
	public void thumbnail(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::thumbnail);
	}

	@GetMapping({Paths.FTP_DOWNLOAD_ENTRY, Paths.FTP_DOWNLOAD_ENTRY + "/"})
	public void downloadEntry(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if ("GET".equals(request.getMethod()) && request.getProtocol().startsWith("HTTP/1.")) {
			response.setHeader(HttpHeaders.CONNECTION, "close");
		}

		ServletProxyExchange.forward(request, response, facade::downloadEntry);
	}

	@PostMapping({Paths.FTP_MAKE_DIRECTORY, Paths.FTP_MAKE_DIRECTORY + "/"})
	public void makeDirectory(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::makeDirectory);
	}

	@PostMapping({Paths.FTP_RENAME, Paths.FTP_RENAME + "/"})
	public void rename(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::rename);
	}

	@PostMapping({Paths.FTP_COPY, Paths.FTP_COPY + "/"})
	public void copy(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::copy);
	}

	@PostMapping({Paths.FTP_MOVE, Paths.FTP_MOVE + "/"})
	public void move(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::move);
	}

	@PostMapping({Paths.FTP_CREATE_UPLOAD, Paths.FTP_CREATE_UPLOAD + "/"})
	public void createUpload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::createUpload);
	}

	@PostMapping({Paths.FTP_COMPLETE_UPLOAD, Paths.FTP_COMPLETE_UPLOAD + "/"})
	public void completeUpload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::completeUpload);
	}

	@PostMapping({Paths.FTP_CREATE_DOWNLOAD, Paths.FTP_CREATE_DOWNLOAD + "/"})
	public void createDownload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::createDownload);
	}

	@PutMapping({Paths.FTP_UPLOAD_ENTRY, Paths.FTP_UPLOAD_ENTRY + "/"})
	public void uploadEntry(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::uploadEntry);
	}

	@DeleteMapping({Paths.FTP_LIST, Paths.FTP_LIST + "/"})
	public void delete(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::delete);
	}

	@DeleteMapping({Paths.FTP_CANCEL_UPLOAD, Paths.FTP_CANCEL_UPLOAD + "/"})
	public void cancelUpload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::cancelUpload);
	}

	@DeleteMapping({Paths.FTP_CANCEL_DOWNLOAD, Paths.FTP_CANCEL_DOWNLOAD + "/"})
	public void cancelDownload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::cancelDownload);
	}
}
