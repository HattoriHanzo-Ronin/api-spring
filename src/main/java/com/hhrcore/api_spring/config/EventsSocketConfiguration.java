package com.hhrcore.api_spring.config;

import java.util.Map;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketProxyDependencies;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketUpstreamSettings;
import com.hhrcore.api_spring.utils.websocket.proxy.impl.EventSocketHandshake;
import com.hhrcore.api_spring.utils.websocket.proxy.impl.WebSocketProxyHandler;
import com.hhrcore.api_spring.utils.websocket.upstream.WebSocketUpstream;
import com.hhrcore.api_spring.utils.websocket.upstream.impl.JdkWebSocketUpstream;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.handler.SimpleUrlHandlerMapping;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.OriginHandshakeInterceptor;
import org.springframework.web.socket.server.support.WebSocketHttpRequestHandler;

/**
 * Public events WebSocket mapping
 *
 * @author HattoriHanzo-Ronin
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
class EventsSocketConfiguration {

	@Bean
	SimpleUrlHandlerMapping eventsMapping(NodeApiProperties node, AuthProperties auth) {
		WebSocketUpstream upstream = new JdkWebSocketUpstream(new WebSocketUpstreamSettings(node.baseUrl(), node.connectTimeout()));
		WebSocketHandler events = new WebSocketProxyHandler(new WebSocketProxyDependencies(upstream, false));
		WebSocketHttpRequestHandler handler = new WebSocketHttpRequestHandler(events);
		handler.setHandshakeInterceptors(java.util.List.of(new OriginHandshakeInterceptor(auth.allowedOrigins()), new EventSocketHandshake()));
		SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
		mapping.setUrlMap(Map.of("/events/*", handler));
		mapping.setOrder(-1);
		return mapping;
	}
}
