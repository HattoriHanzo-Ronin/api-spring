package com.hhrcore.api_spring.records.proxy;

import com.hhrcore.api_spring.records.utils.http.ProxyRequest;
import com.hhrcore.api_spring.utils.http.request.ProxyResponseWriter;

/**
 * Parameters for forwarding an API exchange
 *
 * @author HattoriHanzo-Ronin
 */
public record ProxyExchange(ProxyRequest request, ProxyResponseWriter writer) {
}
