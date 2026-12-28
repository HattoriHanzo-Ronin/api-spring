package com.hhrcore.api_spring.records.utils.http;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.util.LinkedMultiValueMap;
import static org.assertj.core.api.Assertions.*;

class ApiRequestParamsTests {

	@Test
	void rejectsExternalUrlsAndQueryFragmentsInPaths() {
		for (String path : List.of("https://other.invalid", "//other.invalid", "/path?token=secret", "/path#fragment", "/\\other")) {
			assertThatIllegalArgumentException().isThrownBy(() -> new ApiRequestParams<>(HttpMethod.GET, path, null, null, null, null, ParameterizedTypeReference.forType(String.class)));
		}
	}

	@Test
	void copiesMutableHeadersAndQueryValues() {
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth("original");
		LinkedMultiValueMap<String, String> query = new LinkedMultiValueMap<>();
		query.add("dir", "original");
		ApiRequestParams<String> params = new ApiRequestParams<>(HttpMethod.GET, "/items", null, query, headers, null, ParameterizedTypeReference.forType(String.class));
		headers.setBearerAuth("changed");
		query.get("dir").add("changed");
		assertThat(params.headers().getFirst("Authorization")).isEqualTo("Bearer original");
		assertThat(params.query().get("dir")).containsExactly("original");
		assertThatThrownBy(() -> params.query().add("dir", "changed")).isInstanceOf(UnsupportedOperationException.class);
	}
}
