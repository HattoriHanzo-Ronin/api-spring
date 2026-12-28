package com.hhrcore.api_spring.utils;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import static org.assertj.core.api.Assertions.*;

class HttpHeadersUtilsTests {

	@Test
	void removesTransportAndConnectionNominatedHeadersAndPreservesApplicationHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.set("Connection", "X-Internal, Keep-Alive");
		headers.set("X-Internal", "private");
		headers.set("Content-Length", "500");
		headers.set("Transfer-Encoding", "chunked");
		headers.set("Data-Version", "v1");
		headers.set("ETag", "\"v1\"");
		headers.add("Set-Cookie", "first=1; HttpOnly");
		headers.add("Set-Cookie", "second=2; HttpOnly");
		HttpHeaders result = HttpHeadersUtils.copyEndToEnd(headers);
		assertThat(result.headerNames()).doesNotContain("Connection", "X-Internal", "Content-Length", "Transfer-Encoding");
		assertThat(result.getFirst("Data-Version")).isEqualTo("v1");
		assertThat(result.getETag()).isEqualTo("\"v1\"");
		assertThat(result.get("Set-Cookie")).hasSize(2);
	}
}
