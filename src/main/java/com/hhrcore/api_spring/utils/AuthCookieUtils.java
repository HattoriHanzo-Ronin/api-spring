package com.hhrcore.api_spring.utils;

import java.time.Duration;
import org.springframework.http.ResponseCookie;

/**
 * Authentication cookie attributes and lifetime
 *
 * @author HattoriHanzo-Ronin
 */
public final class AuthCookieUtils {

	public static final String ACCESS_COOKIE = "__Host-api-access";
	public static final String REFRESH_COOKIE = "__Host-api-refresh";
	public static final String CSRF_COOKIE = "__Host-api-csrf";

	private AuthCookieUtils() {
	}

	/**
	 * Builds a secure browser credential cookie
	 *
	 * @param name Cookie name
	 * @param value Opaque credential, or empty when deleting
	 * @param maxAge Cookie lifetime, or zero when deleting
	 * @return Host-only cookie
	 */
	public static ResponseCookie create(String name, String value, Duration maxAge) {
		return ResponseCookie.from(name, value).httpOnly(true).secure(true).sameSite("Lax").path("/").maxAge(maxAge).build();
	}
}
