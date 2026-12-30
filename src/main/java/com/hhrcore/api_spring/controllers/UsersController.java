package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.UsersFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Users endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class UsersController {

	private final UsersFacade facade;

	public UsersController(UsersFacade facade) {
		this.facade = facade;
	}

	@GetMapping({Paths.USERS_LIST, Paths.USERS_LIST + "/"})
	public void list(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::list);
	}

	@GetMapping({Paths.USERS_GET, Paths.USERS_GET + "/"})
	public void get(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::get);
	}

	@PostMapping({Paths.USERS_LIST, Paths.USERS_LIST + "/"})
	public void create(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::create);
	}

	@RequestMapping(path = {Paths.USERS_LIST, Paths.USERS_LIST + "/"}, method = {RequestMethod.PUT, RequestMethod.PATCH})
	public void update(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::update);
	}

	@RequestMapping(path = {Paths.USERS_CHANGE_PASSWORD, Paths.USERS_CHANGE_PASSWORD + "/"}, method = {RequestMethod.PUT, RequestMethod.PATCH})
	public void changePassword(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::changePassword);
	}

	@DeleteMapping({Paths.USERS_GET, Paths.USERS_GET + "/"})
	public void delete(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::delete);
	}
}
