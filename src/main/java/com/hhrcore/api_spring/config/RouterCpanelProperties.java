package com.hhrcore.api_spring.config;

import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Internal origin of the router panel service
 *
 * @author HattoriHanzo-Ronin
 */
@ConfigurationProperties("api.router-cpanel")
public record RouterCpanelProperties(URI baseUrl) {

	public RouterCpanelProperties {
		if (baseUrl == null || baseUrl.getHost() == null || baseUrl.getRawUserInfo() != null || baseUrl.getRawQuery() != null
				|| baseUrl.getRawFragment() != null || baseUrl.getPort() > 65535
				|| !(baseUrl.getRawPath().isEmpty() || "/".equals(baseUrl.getRawPath()))
				|| !("http".equalsIgnoreCase(baseUrl.getScheme()) || "https".equalsIgnoreCase(baseUrl.getScheme()))) {
			throw new IllegalArgumentException("ROUTER_CPANEL_URL requires an HTTP(S) origin without credentials, path, query or fragment");
		}
	}
}
