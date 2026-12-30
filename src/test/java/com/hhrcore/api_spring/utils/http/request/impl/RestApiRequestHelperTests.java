package com.hhrcore.api_spring.utils.http.request.impl;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import com.hhrcore.api_spring.utils.error.ApiCommunicationException;
import com.hhrcore.api_spring.utils.error.UpstreamApiException;
import com.hhrcore.api_spring.utils.http.request.ApiRequestHelper;
import com.hhrcore.api_spring.records.utils.http.ApiRequestParams;
import com.hhrcore.api_spring.records.utils.http.ApiRequestClients;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class RestApiRequestHelperTests {

	private MockRestServiceServer server;
	private ApiRequestHelper helper;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl("http://node.internal");
		server = MockRestServiceServer.bindTo(builder).build();
		RestClient client = builder.build();
		helper = new RestApiRequestHelper(new ApiRequestClients(client, client));
	}

	@Test
	void sendsEncodedParametersAuthHeadersAndDeleteBodyAndReadsGenericResponse() {
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth("opaque-token");
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Connection", "X-Internal");
		headers.set("X-Internal", "must-not-forward");
		LinkedMultiValueMap<String, String> query = new LinkedMultiValueMap<>();
		query.add("dir", "folder a/+&");
		query.add("dir", "other");
		server.expect(requestTo("http://node.internal/items/a%2Fb%20c?dir=folder%20a%2F%2B%26&dir=other"))
				.andExpect(method(HttpMethod.DELETE)).andExpect(header("Authorization", "Bearer opaque-token"))
				.andExpect(headerDoesNotExist("X-Internal")).andExpect(content().json("{\"id\":\"1\"}"))
				.andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body("[{\"id\":\"1\"}]").header("Data-Version", "v1"));
		ApiRequestParams<List<Map<String, String>>> params = new ApiRequestParams<>(HttpMethod.DELETE, "/items/{id}", Map.of("id", "a/b c"), query, headers, Map.of("id", "1"), new ParameterizedTypeReference<>() {});
		var response = helper.request(params);
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(response.getBody()).containsExactly(Map.of("id", "1"));
		assertThat(response.getHeaders().getFirst("Data-Version")).isEqualTo("v1");
		assertThat(params.toString()).doesNotContain("opaque-token", "folder", "1");
		server.verify();
	}

	@Test
	void preservesErrorStatusCodeDetailsAndAlternativeLogShape() {
		for (String error : List.of("{\"code\":\"VALIDATION_FAILED\",\"message\":\"Invalid input\",\"details\":[{\"field\":\"id\",\"message\":\"Required\"}]}", "{\"error\":\"Logs not found\"}")) {
			server.reset();
			server.expect(requestTo("http://node.internal/items")).andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY).contentType(MediaType.APPLICATION_JSON).body(error).header("Data-Version", "v1"));
			assertThatThrownBy(() -> helper.request(params(String.class))).isInstanceOfSatisfying(UpstreamApiException.class, exception -> {
				assertThat(exception.getResponse().getStatusCode().value()).isEqualTo(422);
				assertThat(exception.getResponse().getBody()).isEqualTo(error.getBytes(StandardCharsets.UTF_8));
				assertThat(exception.getResponse().getHeaders().getFirst("Data-Version")).isEqualTo("v1");
			});
			server.verify();
		}
	}

	@Test
	void preservesBodylessStatuses() {
		for (HttpStatus status : List.of(HttpStatus.NO_CONTENT, HttpStatus.NOT_MODIFIED)) {
			server.reset();
			server.expect(requestTo("http://node.internal/items")).andRespond(withStatus(status).header("ETag", "\"v1\""));
			var response = helper.request(params(Void.class));
			assertThat(response.getStatusCode()).isEqualTo(status);
			assertThat(response.getBody()).isNull();
			assertThat(response.getHeaders().getETag()).isEqualTo("\"v1\"");
			server.verify();
		}
	}

	@Test
	void preservesBufferedBinaryResponses() {
		byte[] bytes = {0, 1, -1, 2};
		server.expect(requestTo("http://node.internal/items")).andRespond(withSuccess(bytes, MediaType.APPLICATION_OCTET_STREAM));
		assertThat(helper.request(params(byte[].class)).getBody()).isEqualTo(bytes);
		server.verify();
	}

	@Test
	void classifiesTimeoutAndConnectionFailureWithoutRetrying() {
		for (java.io.IOException failure : List.of(new SocketTimeoutException("secret-uri"), new ConnectException("secret-uri"))) {
			server.reset();
			server.expect(requestTo("http://node.internal/items")).andRespond(withException(failure));
			assertThatThrownBy(() -> helper.request(params(String.class))).isInstanceOfSatisfying(ApiCommunicationException.class, exception -> {
				assertThat(exception.isTimeout()).isEqualTo(failure instanceof SocketTimeoutException);
				assertThat(exception.getMessage()).doesNotContain("secret-uri");
				assertThat(exception.getCause()).isNotNull();
			});
			server.verify();
		}
	}

	@Test
	void mapsInvalidUpstreamJsonToCommunicationFailure() {
		server.expect(requestTo("http://node.internal/items")).andRespond(withSuccess("invalid-json", MediaType.APPLICATION_JSON));
		assertThatThrownBy(() -> helper.request(params(Map.class))).isInstanceOf(ApiCommunicationException.class);
		server.verify();
	}

	private <T> ApiRequestParams<T> params(Class<T> responseType) {
		return new ApiRequestParams<>(HttpMethod.GET, "/items", null, null, null, null, ParameterizedTypeReference.forType(responseType));
	}
}
