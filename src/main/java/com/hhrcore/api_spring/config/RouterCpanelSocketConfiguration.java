package com.hhrcore.api_spring.config;

import java.util.List;
import java.util.Map;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketProxyDependencies;
import com.hhrcore.api_spring.records.utils.websocket.WebSocketUpstreamSettings;
import com.hhrcore.api_spring.utils.websocket.proxy.impl.RouterCpanelSocketHandshake;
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
 * Public router panel VNC mapping
 *
 * @author HattoriHanzo-Ronin
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
class RouterCpanelSocketConfiguration {

	@Bean
	SimpleUrlHandlerMapping routerCpanelSocketMapping(RouterCpanelProperties panel, NodeApiProperties network, AuthProperties auth) {
		WebSocketUpstream upstream = new JdkWebSocketUpstream(new WebSocketUpstreamSettings(panel.baseUrl(), network.connectTimeout()));
		WebSocketHandler vnc = new WebSocketProxyHandler(new WebSocketProxyDependencies(upstream, true));
		WebSocketHttpRequestHandler handler = new WebSocketHttpRequestHandler(vnc);
		handler.setHandshakeInterceptors(List.of(new OriginHandshakeInterceptor(auth.allowedOrigins()), new RouterCpanelSocketHandshake()));
		SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
		mapping.setUrlMap(Map.of(RouterCpanelRoutes.SOCKET, handler, RouterCpanelRoutes.PREFIX + RouterCpanelRoutes.SOCKET, handler));
		mapping.setOrder(-1);
		return mapping;
	}
}
