package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.DevicesFacade;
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
 * Devices endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class DevicesController {

	private final DevicesFacade facade;

	public DevicesController(DevicesFacade facade) {
		this.facade = facade;
	}

	@GetMapping({Paths.DEVICES_LIST, Paths.DEVICES_LIST + "/"})
	public void list(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::list);
	}

	@GetMapping({Paths.DEVICES_LIST_ALLOWED, Paths.DEVICES_LIST_ALLOWED + "/"})
	public void listAllowed(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::listAllowed);
	}

	@GetMapping({Paths.DEVICES_LIST_NOT_ALLOWED, Paths.DEVICES_LIST_NOT_ALLOWED + "/"})
	public void listNotAllowed(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::listNotAllowed);
	}

	@PostMapping({Paths.DEVICES_LIST, Paths.DEVICES_LIST + "/"})
	public void create(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::create);
	}

	@PostMapping({Paths.DEVICES_CREATE_ROUTER_PANEL, Paths.DEVICES_CREATE_ROUTER_PANEL + "/"})
	public void createRouterPanel(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::createRouterPanel);
	}

	@PostMapping({Paths.DEVICES_NAVIGATE_ROUTER_PANEL, Paths.DEVICES_NAVIGATE_ROUTER_PANEL + "/"})
	public void navigateRouterPanel(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::navigateRouterPanel);
	}

	@RequestMapping(path = {Paths.DEVICES_LIST, Paths.DEVICES_LIST + "/"}, method = {RequestMethod.PUT, RequestMethod.PATCH})
	public void update(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::update);
	}

	@DeleteMapping({Paths.DEVICES_DELETE, Paths.DEVICES_DELETE + "/"})
	public void delete(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::delete);
	}

	@DeleteMapping({Paths.DEVICES_CLOSE_ROUTER_PANEL, Paths.DEVICES_CLOSE_ROUTER_PANEL + "/"})
	public void closeRouterPanel(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::closeRouterPanel);
	}
}
