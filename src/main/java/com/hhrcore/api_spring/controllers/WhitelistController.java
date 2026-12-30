package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.WhitelistFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Whitelist endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class WhitelistController {

	private final WhitelistFacade facade;

	public WhitelistController(WhitelistFacade facade) {
		this.facade = facade;
	}

	@PostMapping({Paths.WHITELIST_ADD, Paths.WHITELIST_ADD + "/"})
	public void add(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::add);
	}

	@DeleteMapping({Paths.WHITELIST_ADD, Paths.WHITELIST_ADD + "/"})
	public void remove(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::remove);
	}
}
