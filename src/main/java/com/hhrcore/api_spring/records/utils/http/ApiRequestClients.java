package com.hhrcore.api_spring.records.utils.http;

import org.springframework.web.client.RestClient;

/**
 * HTTP clients with different request timeout policies
 *
 * @author HattoriHanzo-Ronin
 */
public record ApiRequestClients(RestClient requests, RestClient withoutRequestTimeout) {
}
