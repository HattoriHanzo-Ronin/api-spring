package com.hhrcore.api_spring;

import java.net.URI;
import java.net.http.HttpClient;
import com.hhrcore.api_spring.config.NodeApiProperties;
import com.hhrcore.api_spring.config.RouterCpanelProperties;
import com.hhrcore.api_spring.records.utils.http.ApiRequestClients;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import com.hhrcore.api_spring.utils.http.request.impl.RestApiRequestHelper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Spring API entry point
 *
 * @author HattoriHanzo-Ronin
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableConfigurationProperties({NodeApiProperties.class, RouterCpanelProperties.class})
public class ApiSpringApplication {

	/**
	 * Starts the Spring API
	 *
	 * @param args Command-line arguments passed to Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(ApiSpringApplication.class, args);
	}

	@Bean
	@Primary
	static ApiRequestHelper apiRequestHelper(NodeApiProperties properties) {
		return ApiSpringApplication.requestHelper(properties.baseUrl(), properties);
	}

	@Bean
	static ApiRequestHelper routerCpanelRequestHelper(RouterCpanelProperties panel, NodeApiProperties properties) {
		return ApiSpringApplication.requestHelper(panel.baseUrl(), properties);
	}

	private static ApiRequestHelper requestHelper(URI baseUrl, NodeApiProperties properties) {
		HttpClient httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(properties.connectTimeout()).followRedirects(HttpClient.Redirect.NEVER).build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(properties.requestTimeout());
		RestClient.Builder client = RestClient.builder().baseUrl(baseUrl.toString());
		RestClient requests = client.clone().requestFactory(factory).build();
		RestClient withoutRequestTimeout = client.requestFactory(new JdkClientHttpRequestFactory(httpClient)).build();
		return new RestApiRequestHelper(new ApiRequestClients(requests, withoutRequestTimeout));
	}
}
