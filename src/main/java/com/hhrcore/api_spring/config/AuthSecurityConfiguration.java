package com.hhrcore.api_spring.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.function.Supplier;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import com.hhrcore.api_spring.facades.AuthFacade;
import com.hhrcore.api_spring.records.auth.WebAuthDependencies;
import com.hhrcore.api_spring.records.utils.error.ApiErrorResponse;
import com.hhrcore.api_spring.utils.AuthCookieUtils;
import com.hhrcore.api_spring.utils.ProxyCredentialsUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

/**
 * Authentication proxy security configuration
 *
 * @author HattoriHanzo-Ronin
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(AuthProperties.class)
class AuthSecurityConfiguration {

	private static final Pattern BEARER = Pattern.compile("Bearer [A-Za-z0-9._~+/-]+=*", Pattern.CASE_INSENSITIVE);
	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Bean
	WebAuthDependencies webAuthDependencies(AuthFacade facade, AuthProperties properties) {
		return new WebAuthDependencies(facade, properties);
	}

	@Bean
	StrictHttpFirewall httpFirewall() {
		StrictHttpFirewall firewall = new StrictHttpFirewall();
		firewall.setAllowUrlEncodedPercent(true);
		return firewall;
	}

	@Bean
	SecurityFilterChain authSecurity(HttpSecurity http, AuthProperties properties) throws Exception {
		var paths = PathPatternRequestMatcher.withDefaults();
		RequestMatcher nativeLogout = paths.matcher(HttpMethod.DELETE, "/auth");
		RequestMatcher webLogout = paths.matcher(HttpMethod.DELETE, "/auth/web");
		RequestMatcher webLogin = paths.matcher(HttpMethod.POST, "/auth/web");
		RequestMatcher webRefresh = paths.matcher(HttpMethod.POST, "/auth/web/refresh");
		RequestMatcher publicResource = request -> {
			return NodeRoutes.matches(request.getMethod(), request.getRequestURI().substring(request.getContextPath().length()));
		};
		RequestMatcher cookieMutation = request -> {
			return publicResource.matches(request) && request.getHeader(HttpHeaders.AUTHORIZATION) == null
				&& ProxyCredentialsUtils.cookieToken(request.getCookies()) != null
				&& !List.of("GET", "HEAD", "OPTIONS", "TRACE").contains(request.getMethod());
		};

		CookieCsrfTokenRepository csrf = new CookieCsrfTokenRepository();
		csrf.setCookieName(AuthCookieUtils.CSRF_COOKIE);
		csrf.setCookieCustomizer(cookie -> cookie.path("/").secure(true).httpOnly(true).sameSite("Lax"));

		return http.cors(cors -> cors.configurationSource(corsSource(properties)))
				.csrf(config -> {
					config.csrfTokenRepository(csrf).csrfTokenRequestHandler(new HeaderCsrfTokenHandler())
						.requireCsrfProtectionMatcher(request -> {
							return webLogin.matches(request) || webRefresh.matches(request) || webLogout.matches(request) || cookieMutation.matches(request);
						});
				})
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.requestCache(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.exceptionHandling(errors -> {
					errors.authenticationEntryPoint((request, response, exception) -> AuthSecurityConfiguration.authenticationRequired(response, nativeLogout.matches(request) || publicResource.matches(request)))
						.accessDeniedHandler((request, response, exception) -> {
							AuthSecurityConfiguration.writeError(response, HttpServletResponse.SC_FORBIDDEN, new ApiErrorResponse("ACCESS_DENIED", "Acceso denegado"));
						});
				})
				.authorizeHttpRequests(routes -> {
					routes.requestMatchers(nativeLogout).access((authentication, context) -> {
							var values = context.getRequest().getHeaders(HttpHeaders.AUTHORIZATION);
							boolean present = values.hasMoreElements() && AuthSecurityConfiguration.BEARER.matcher(values.nextElement()).matches()
									&& !values.hasMoreElements();
							return new AuthorizationDecision(present);
						})
						.requestMatchers(webLogout).access((authentication, context) -> {
							Cookie[] cookies = context.getRequest().getCookies();
							boolean present = cookies != null && Arrays.stream(cookies)
									.filter(cookie -> AuthCookieUtils.ACCESS_COOKIE.equals(cookie.getName())).count() == 1
									&& Arrays.stream(cookies).anyMatch(cookie -> {
										return AuthCookieUtils.ACCESS_COOKIE.equals(cookie.getName())
												&& AuthSecurityConfiguration.BEARER.matcher("Bearer " + cookie.getValue()).matches();
									});
							return new AuthorizationDecision(present);
						})
						.requestMatchers(publicResource).access((authentication, context) -> {
							return new AuthorizationDecision(ProxyCredentialsUtils.authorization(context.getRequest()) != null);
						})
						.anyRequest().permitAll();
				})
				.build();
	}

	private UrlBasedCorsConfigurationSource corsSource(AuthProperties properties) {
		CorsConfiguration cors = new CorsConfiguration();
		cors.setAllowedOrigins(properties.allowedOrigins());
		cors.setAllowedMethods(List.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		cors.setAllowedHeaders(List.of(HttpHeaders.CONTENT_TYPE, HttpHeaders.CONTENT_ENCODING, HttpHeaders.AUTHORIZATION, HttpHeaders.RANGE, HttpHeaders.IF_RANGE,
				HttpHeaders.IF_MATCH, HttpHeaders.IF_NONE_MATCH, HttpHeaders.IF_MODIFIED_SINCE, HttpHeaders.IF_UNMODIFIED_SINCE, "X-XSRF-TOKEN"));
		cors.setAllowCredentials(true);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/auth", cors);
		cors.setExposedHeaders(List.of(HttpHeaders.CONTENT_DISPOSITION, HttpHeaders.CONTENT_RANGE, HttpHeaders.ACCEPT_RANGES, HttpHeaders.ETAG,
				HttpHeaders.ALLOW, "Data-Version", "Devices-Version", "Whitelist-Version", "Origin-Version", "Destination-Version"));
		source.registerCorsConfiguration("/auth/**", cors);
		for (String prefix : List.of("users", "devices", "whitelist", "ftp", "operations", "socket-sessions")) {
			source.registerCorsConfiguration("/" + prefix, cors);
			source.registerCorsConfiguration("/" + prefix + "/**", cors);
		}

		source.registerCorsConfiguration("/api/logs", cors);
		source.registerCorsConfiguration("/api/logs/", cors);
		return source;
	}

	private static void authenticationRequired(HttpServletResponse response, boolean bearer) throws IOException {
		if (bearer) {
			response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
		}

		AuthSecurityConfiguration.writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
				new ApiErrorResponse("AUTHENTICATION_REQUIRED", "Autenticación requerida"));
	}

	private static void writeError(HttpServletResponse response, int status, ApiErrorResponse error) throws IOException {
		response.setStatus(status);
		response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.getWriter().write(AuthSecurityConfiguration.MAPPER.writeValueAsString(error));
	}

	private static final class HeaderCsrfTokenHandler implements CsrfTokenRequestHandler {

		private final CsrfTokenRequestHandler delegate = new XorCsrfTokenRequestAttributeHandler();

		@Override
		public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> token) {
			delegate.handle(request, response, token);
		}

		@Override
		public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken token) {
			return request.getHeader(token.getHeaderName()) == null ? null : delegate.resolveCsrfTokenValue(request, token);
		}
	}
}
