package com.hhrcore.api_spring.controllers;

import java.io.IOException;
import com.hhrcore.api_spring.config.NodeRoutes.Paths;
import com.hhrcore.api_spring.facades.OperationsFacade;
import com.hhrcore.api_spring.utils.http.ServletProxyExchange;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operations endpoints
 *
 * @author HattoriHanzo-Ronin
 */
@RestController
public class OperationsController {

	private final OperationsFacade facade;

	public OperationsController(OperationsFacade facade) {
		this.facade = facade;
	}

	@GetMapping({Paths.OPERATIONS_LIST_DEVICES, Paths.OPERATIONS_LIST_DEVICES + "/"})
	public void listDevices(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::listDevices);
	}

	@GetMapping({Paths.OPERATIONS_LIST_FAILED_DEVICES, Paths.OPERATIONS_LIST_FAILED_DEVICES + "/"})
	public void listFailedDevices(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::listFailedDevices);
	}

	@GetMapping({Paths.OPERATIONS_LIST_FTP, Paths.OPERATIONS_LIST_FTP + "/"})
	public void listFtp(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::listFtp);
	}

	@RequestMapping(path = {Paths.OPERATIONS_RESOLVE_DEVICE_ITEM, Paths.OPERATIONS_RESOLVE_DEVICE_ITEM + "/"}, method = {RequestMethod.PUT, RequestMethod.PATCH})
	public void resolveDeviceItem(HttpServletRequest request, HttpServletResponse response) throws IOException {
		ServletProxyExchange.forward(request, response, facade::resolveDeviceItem);
	}
}
