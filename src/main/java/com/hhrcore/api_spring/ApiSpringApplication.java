package com.hhrcore.api_spring;

import java.net.http.HttpClient;
import com.hhrcore.api_spring.config.NodeApiProperties;
import com.hhrcore.api_spring.utils.http.ApiRequestHelper;
import com.hhrcore.api_spring.utils.http.impl.NodeApiRequestHelper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Spring API entry point
 *
 * @author HattoriHanzo-Ronin
 */
@SpringBootApplication
@EnableConfigurationProperties(NodeApiProperties.class)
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
	static ApiRequestHelper apiRequestHelper(NodeApiProperties properties) {
		HttpClient httpClient = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).followRedirects(HttpClient.Redirect.NEVER).build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(properties.requestTimeout());
		RestClient client = RestClient.builder().baseUrl(properties.baseUrl().toString()).requestFactory(factory).build();
		return new NodeApiRequestHelper(client);
	}
}
