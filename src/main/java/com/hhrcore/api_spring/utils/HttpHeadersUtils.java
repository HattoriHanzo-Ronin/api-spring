package com.hhrcore.api_spring.utils;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpHeaders;

/**
 * HTTP header utilities
 *
 * @author HattoriHanzo-Ronin
 */
public final class HttpHeadersUtils {

	private static final Set<String> TRANSPORT_HEADERS = Set.of("connection", "keep-alive", "proxy-authenticate", "proxy-authorization",
			"te", "trailer", "transfer-encoding", "upgrade", "host", "content-length");

	private HttpHeadersUtils() {
	}

	/**
	 * Returns headers for a new HTTP hop
	 *
	 * @param source Original headers
	 * @return Independent copy excluding transport-managed and hop-by-hop headers
	 */
	public static HttpHeaders copyEndToEnd(HttpHeaders source) {
		Set<String> excluded = new HashSet<>(HttpHeadersUtils.TRANSPORT_HEADERS);
		for (String connection : source.getOrEmpty(HttpHeaders.CONNECTION)) {
			for (String name : connection.split(",")) {
				excluded.add(name.trim().toLowerCase(Locale.ROOT));
			}
		}

		HttpHeaders result = new HttpHeaders();
		source.forEach((name, values) -> {
			if (!excluded.contains(name.toLowerCase(Locale.ROOT))) {
				result.put(name, List.copyOf(values));
			}
		});
		return result;
	}
}
