package com.hhrcore.api_spring.controllers;

import com.hhrcore.api_spring.config.RouterCpanelRoutes;
import com.hhrcore.api_spring.facades.RouterCpanelFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.server.ResponseStatusException;

/**
 * Public router panel resources
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class RouterCpanelController {

	private final RouterCpanelFacade facade;

	public RouterCpanelController(RouterCpanelFacade facade) {
		this.facade = facade;
	}

	@GetMapping(RouterCpanelRoutes.PREFIX)
	public void viewerEntry(HttpServletRequest request, HttpServletResponse response) {
		String query = request.getQueryString();
		response.setStatus(HttpStatus.PERMANENT_REDIRECT.value());
		response.setHeader(HttpHeaders.LOCATION, request.getContextPath() + RouterCpanelRoutes.PREFIX + "/" + (query == null ? "" : "?" + query));
	}

	@GetMapping({RouterCpanelRoutes.VIEWER, RouterCpanelRoutes.VIEWER + "/**", RouterCpanelRoutes.PREFIX + "/",
			RouterCpanelRoutes.PREFIX + "/viewer.js", RouterCpanelRoutes.PREFIX + RouterCpanelRoutes.VIEWER,
			RouterCpanelRoutes.PREFIX + RouterCpanelRoutes.VIEWER + "/**"})
	public void viewerResource(HttpServletRequest request, HttpServletResponse response) {
		ServletProxyExchange.forwardPublic(request, response, upstreamPath(request), facade::viewerResource);
	}

	@GetMapping({RouterCpanelRoutes.NOVNC + "/**", RouterCpanelRoutes.PREFIX + RouterCpanelRoutes.NOVNC + "/**"})
	public void noVncResource(HttpServletRequest request, HttpServletResponse response) {
		ServletProxyExchange.forwardPublic(request, response, upstreamPath(request), facade::noVncResource);
	}

	@GetMapping({RouterCpanelRoutes.STATUS, RouterCpanelRoutes.PREFIX + RouterCpanelRoutes.STATUS})
	public WebAsyncTask<Void> status(HttpServletRequest request, HttpServletResponse response) {
		if (!"GET".equals(request.getMethod())) {
			response.setHeader(HttpHeaders.ALLOW, "GET");
			throw new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED);
		}

		return ServletProxyExchange.forwardEvents(request, response, upstreamPath(request), facade::status);
	}

	@PostMapping({RouterCpanelRoutes.INTERACTION, RouterCpanelRoutes.PREFIX + RouterCpanelRoutes.INTERACTION})
	public void interaction(HttpServletRequest request, HttpServletResponse response) {
		ServletProxyExchange.forwardPublic(request, response, upstreamPath(request), facade::interaction);
	}

	private String upstreamPath(HttpServletRequest request) {
		return RouterCpanelRoutes.upstreamPath(request.getRequestURI().substring(request.getContextPath().length()));
	}
}
