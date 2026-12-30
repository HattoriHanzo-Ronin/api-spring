package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.SocketSessionsFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SocketSessions endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class SocketSessionsController {

	private final SocketSessionsFacade facade;

	public SocketSessionsController(SocketSessionsFacade facade) {
		this.facade = facade;
	}

	@PostMapping({Paths.SOCKET_SESSIONS_CREATE, Paths.SOCKET_SESSIONS_CREATE + "/"})
	public void create(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::create);
	}

	@PostMapping({Paths.SOCKET_SESSIONS_REFRESH, Paths.SOCKET_SESSIONS_REFRESH + "/"})
	public void refresh(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::refresh);
	}

	@DeleteMapping({Paths.SOCKET_SESSIONS_CLOSE, Paths.SOCKET_SESSIONS_CLOSE + "/"})
	public void close(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::close);
	}
}
