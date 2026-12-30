package com.hhrcore.api_spring.utils;

import java.util.Enumeration;
import java.util.regex.Pattern;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;

/**
 * Credential selection for the upstream gateway
 *
 * @author HattoriHanzo-Ronin
 */
public final class ProxyCredentialsUtils {

	private static final Pattern BEARER = Pattern.compile("Bearer [A-Za-z0-9._~+/-]+=*", Pattern.CASE_INSENSITIVE);

	private ProxyCredentialsUtils() {
	}

	/**
	 * Selects an explicit bearer credential or the browser access cookie
	 *
	 * @param request Incoming request
	 * @return Forwardable bearer header, or null if credentials are missing or malformed
	 */
	public static String authorization(HttpServletRequest request) {
		Enumeration<String> headers = request.getHeaders(HttpHeaders.AUTHORIZATION);
		if (headers.hasMoreElements()) {
			String value = headers.nextElement();
			return !headers.hasMoreElements() && ProxyCredentialsUtils.BEARER.matcher(value).matches() ? value : null;
		}

		String token = ProxyCredentialsUtils.cookieToken(request.getCookies());
		return token == null ? null : "Bearer " + token;
	}

	/**
	 * Extracts a single access cookie
	 *
	 * @param cookies Cookies supplied by the browser
	 * @return Opaque access token, or null for missing or ambiguous credentials
	 */
	public static String cookieToken(Cookie[] cookies) {
		if (cookies == null) {
			return null;
		}

		String token = null;
		for (Cookie cookie : cookies) {
			if (!AuthCookieUtils.ACCESS_COOKIE.equals(cookie.getName())) {
				continue;
			}

			if (token != null || !ProxyCredentialsUtils.BEARER.matcher("Bearer " + cookie.getValue()).matches()) {
				return null;
			}

			token = cookie.getValue();
		}

		return token;
	}
}
