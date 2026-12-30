package com.hhrcore.api_spring.config;

import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

/**
 * Public routes of the router panel
 *
 * @author HattoriHanzo-Ronin
 */
public final class RouterCpanelRoutes {

	public static final String PREFIX = "/router-cpanel";
	public static final String VIEWER = "/viewer";
	public static final String NOVNC = "/noVNC";
	public static final String SOCKET = "/vnc/{sessionId}/socket";
	public static final String STATUS = "/vnc/{sessionId}/status";
	public static final String INTERACTION = "/vnc/{sessionId}/interaction";

	private RouterCpanelRoutes() {
	}

	/**
	 * Returns the original upstream resource path for a matched panel route
	 *
	 * @param requestPath Encoded path relative to the application
	 * @return Encoded path relative to the panel service
	 */
	public static String upstreamPath(String requestPath) {
		String path = requestPath.startsWith(RouterCpanelRoutes.PREFIX + "/")
				? requestPath.substring(RouterCpanelRoutes.PREFIX.length()) : requestPath;
		if ("/".equals(path)) {
			return RouterCpanelRoutes.VIEWER + "/";
		}

		if ("/viewer.js".equals(path)) {
			return RouterCpanelRoutes.VIEWER + "/viewer.js";
		}

		String decoded = UriUtils.decode(path, StandardCharsets.UTF_8);
		if (decoded.indexOf('%') >= 0 || decoded.indexOf('\\') >= 0 || decoded.indexOf(';') >= 0
				|| decoded.chars().filter(character -> character == '/').count() != path.chars().filter(character -> character == '/').count()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}

		for (String segment : decoded.split("/")) {
			if (".".equals(segment) || "..".equals(segment)) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND);
			}
		}

		return path;
	}
}
