package com.hhrcore.api_spring.utils.http.request;

import java.io.IOException;
import com.hhrcore.api_spring.records.utils.http.ProxyResponse;

/**
 * Consumes an upstream response while its connection is open
 *
 * @author HattoriHanzo-Ronin
 */
@FunctionalInterface
public interface ProxyResponseWriter {

	/**
	 * Writes the status, headers and body to the client
	 *
	 * @param response Upstream response
	 * @throws IOException When a stream fails
	 */
	void write(ProxyResponse response) throws IOException;
}
