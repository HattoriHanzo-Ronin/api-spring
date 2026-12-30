package com.hhrcore.api_spring.records.utils.websocket;

import java.net.URI;
import java.time.Duration;

public record WebSocketUpstreamSettings(URI baseUrl, Duration connectTimeout) {
}
