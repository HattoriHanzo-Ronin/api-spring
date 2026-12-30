package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.LogsFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Logs endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class LogsController {

	private final LogsFacade facade;

	public LogsController(LogsFacade facade) {
		this.facade = facade;
	}

	@RequestMapping({Paths.LOGS_GET_LOGS, Paths.LOGS_GET_LOGS + "/"})
	public void getLogs(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::getLogs);
	}
}
