package com.hhrcore.api_spring.records.utils.websocket;

import com.hhrcore.api_spring.utils.websocket.upstream.WebSocketUpstream;

public record WebSocketProxyDependencies(WebSocketUpstream upstream, boolean partialMessages) {
}
