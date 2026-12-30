package com.hhrcore.api_spring.config;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import com.hhrcore.api_spring.records.utils.http.ProxyRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * Public upstream operations and their supported methods
 *
 * @author HattoriHanzo-Ronin
 */
public enum NodeRoutes {

	USERS_LIST(Paths.USERS_LIST, "GET"),
	USERS_GET(Paths.USERS_GET, "GET"),
	USERS_CREATE(Paths.USERS_LIST, "POST"),
	USERS_UPDATE(Paths.USERS_LIST, "PUT", "PATCH"),
	USERS_CHANGE_PASSWORD(Paths.USERS_CHANGE_PASSWORD, "PUT", "PATCH"),
	USERS_DELETE(Paths.USERS_GET, "DELETE"),
	DEVICES_LIST(Paths.DEVICES_LIST, "GET"),
	DEVICES_LIST_ALLOWED(Paths.DEVICES_LIST_ALLOWED, "GET"),
	DEVICES_LIST_NOT_ALLOWED(Paths.DEVICES_LIST_NOT_ALLOWED, "GET"),
	DEVICES_CREATE(Paths.DEVICES_LIST, "POST"),
	DEVICES_CREATE_ROUTER_PANEL(Paths.DEVICES_CREATE_ROUTER_PANEL, "POST"),
	DEVICES_NAVIGATE_ROUTER_PANEL(Paths.DEVICES_NAVIGATE_ROUTER_PANEL, "POST"),
	DEVICES_UPDATE(Paths.DEVICES_LIST, "PUT", "PATCH"),
	DEVICES_DELETE(Paths.DEVICES_DELETE, "DELETE"),
	DEVICES_CLOSE_ROUTER_PANEL(Paths.DEVICES_CLOSE_ROUTER_PANEL, "DELETE"),
	WHITELIST_ADD(Paths.WHITELIST_ADD, "POST"),
	WHITELIST_REMOVE(Paths.WHITELIST_ADD, "DELETE"),
	FTP_LIST(Paths.FTP_LIST, "GET"),
	FTP_THUMBNAIL(Paths.FTP_THUMBNAIL, "GET"),
	FTP_DOWNLOAD_ENTRY(Paths.FTP_DOWNLOAD_ENTRY, "GET"),
	FTP_MAKE_DIRECTORY(Paths.FTP_MAKE_DIRECTORY, "POST"),
	FTP_RENAME(Paths.FTP_RENAME, "POST"),
	FTP_COPY(Paths.FTP_COPY, "POST"),
	FTP_MOVE(Paths.FTP_MOVE, "POST"),
	FTP_CREATE_UPLOAD(Paths.FTP_CREATE_UPLOAD, "POST"),
	FTP_COMPLETE_UPLOAD(Paths.FTP_COMPLETE_UPLOAD, "POST"),
	FTP_CREATE_DOWNLOAD(Paths.FTP_CREATE_DOWNLOAD, "POST"),
	FTP_UPLOAD_ENTRY(Paths.FTP_UPLOAD_ENTRY, "PUT"),
	FTP_DELETE(Paths.FTP_LIST, "DELETE"),
	FTP_CANCEL_UPLOAD(Paths.FTP_CANCEL_UPLOAD, "DELETE"),
	FTP_CANCEL_DOWNLOAD(Paths.FTP_CANCEL_DOWNLOAD, "DELETE"),
	OPERATIONS_LIST_DEVICES(Paths.OPERATIONS_LIST_DEVICES, "GET"),
	OPERATIONS_LIST_FAILED_DEVICES(Paths.OPERATIONS_LIST_FAILED_DEVICES, "GET"),
	OPERATIONS_LIST_FTP(Paths.OPERATIONS_LIST_FTP, "GET"),
	OPERATIONS_RESOLVE_DEVICE_ITEM(Paths.OPERATIONS_RESOLVE_DEVICE_ITEM, "PUT", "PATCH"),
	SOCKET_SESSIONS_CREATE(Paths.SOCKET_SESSIONS_CREATE, "POST"),
	SOCKET_SESSIONS_REFRESH(Paths.SOCKET_SESSIONS_REFRESH, "POST"),
	SOCKET_SESSIONS_CLOSE(Paths.SOCKET_SESSIONS_CLOSE, "DELETE"),
	LOGS_GET_LOGS(Paths.LOGS_GET_LOGS);

	private final PathPattern pattern;
	private final List<String> methods;

	NodeRoutes(String path, String... methods) {
		PathPatternParser parser = new PathPatternParser();
		parser.setCaseSensitive(false);
		pattern = parser.parse(path);
		this.methods = List.of(methods);
	}

	/**
	 * Checks whether a request targets a public operation
	 *
	 * @param method HTTP request method
	 * @param path Request path relative to the application context
	 * @return True when the route and method belong to the public API
	 */
	public static boolean matches(String method, String path) {
		PathContainer request = NodeRoutes.pathContainer(path);
		return Arrays.stream(NodeRoutes.values()).anyMatch(route -> route.allows(method) && route.match(request) != null);
	}

	/**
	 * Checks whether the path is registered for any public operation
	 *
	 * @param path Request path relative to the application context
	 * @return True when the path belongs to the public API
	 */
	public static boolean containsPath(String path) {
		PathContainer request = NodeRoutes.pathContainer(path);
		return Arrays.stream(NodeRoutes.values()).anyMatch(route -> route.match(request) != null);
	}

	/**
	 * Builds the upstream request for this operation
	 *
	 * @param incoming Incoming request with its original path
	 * @return Request with a canonical upstream path
	 */
	public ProxyRequest request(ProxyRequest incoming) {
		PathPattern.PathMatchInfo match = match(NodeRoutes.pathContainer(incoming.encodedPath()));
		if (!allows(incoming.method().name()) || match == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}

		String path = UriComponentsBuilder.fromPath(pattern.getPatternString()).encode().buildAndExpand(match.getUriVariables()).toUriString();
		return new ProxyRequest(incoming.method(), path, incoming.rawQuery(), incoming.headers(), incoming.body(), incoming.contentLength());
	}

	private boolean allows(String method) {
		if (methods.isEmpty()) {
			return !"CONNECT".equals(method) && !"TRACE".equals(method);
		}

		return methods.contains(method) || ("HEAD".equals(method) && methods.contains("GET"));
	}

	private PathPattern.PathMatchInfo match(PathContainer path) {
		PathPattern.PathMatchInfo match = pattern.matchAndExtract(path);
		if (match == null) {
			return null;
		}

		Map<String, String> variables = match.getUriVariables();
		return variables.values().stream().anyMatch(value -> value.equals(".") || value.equals("..") || value.contains("/") || value.contains("\\"))
				? null : match;
	}

	private static PathContainer pathContainer(String path) {
		String candidate = path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
		return PathContainer.parsePath(candidate);
	}

	/**
	 * Paths shared by MVC mappings and upstream operations
	 *
	 * @author HattoriHanzo-Ronin
	 */
	public static final class Paths {

		public static final String USERS_LIST = "/users";
		public static final String USERS_GET = "/users/{id}";
		public static final String USERS_CHANGE_PASSWORD = "/users/password";
		public static final String DEVICES_LIST = "/devices";
		public static final String DEVICES_LIST_ALLOWED = "/devices/allowed/{id}";
		public static final String DEVICES_LIST_NOT_ALLOWED = "/devices/notallowed/{id}";
		public static final String DEVICES_CREATE_ROUTER_PANEL = "/devices/{routerId}/cpanel";
		public static final String DEVICES_NAVIGATE_ROUTER_PANEL = "/devices/cpanel/{sessionId}/navigation";
		public static final String DEVICES_DELETE = "/devices/{id}";
		public static final String DEVICES_CLOSE_ROUTER_PANEL = "/devices/cpanel/{sessionId}";
		public static final String WHITELIST_ADD = "/whitelist/{id}";
		public static final String FTP_LIST = "/ftp";
		public static final String FTP_THUMBNAIL = "/ftp/thumbnail/{name}";
		public static final String FTP_DOWNLOAD_ENTRY = "/ftp/downloads/{id}/entries";
		public static final String FTP_MAKE_DIRECTORY = "/ftp/mkdir";
		public static final String FTP_RENAME = "/ftp/rename";
		public static final String FTP_COPY = "/ftp/copy";
		public static final String FTP_MOVE = "/ftp/move";
		public static final String FTP_CREATE_UPLOAD = "/ftp/uploads";
		public static final String FTP_COMPLETE_UPLOAD = "/ftp/uploads/{id}/complete";
		public static final String FTP_CREATE_DOWNLOAD = "/ftp/downloads";
		public static final String FTP_UPLOAD_ENTRY = "/ftp/uploads/{id}/entries";
		public static final String FTP_CANCEL_UPLOAD = "/ftp/uploads/{id}";
		public static final String FTP_CANCEL_DOWNLOAD = "/ftp/downloads/{id}";
		public static final String OPERATIONS_LIST_DEVICES = "/operations/devices";
		public static final String OPERATIONS_LIST_FAILED_DEVICES = "/operations/devices/failed";
		public static final String OPERATIONS_LIST_FTP = "/operations/ftp";
		public static final String OPERATIONS_RESOLVE_DEVICE_ITEM = "/operations/devices/{id}/items/{itemId}";
		public static final String SOCKET_SESSIONS_CREATE = "/socket-sessions";
		public static final String SOCKET_SESSIONS_REFRESH = "/socket-sessions/{id}/refresh";
		public static final String SOCKET_SESSIONS_CLOSE = "/socket-sessions/{id}";
		public static final String LOGS_GET_LOGS = "/api/logs";

		private Paths() {
		}
	}
}
