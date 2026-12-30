package com.hhrcore.api_spring.utils.http.sse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class ServletEventStreamTests {

	@Test
	void cancelsIdleUpstreamAfterTheClientDisconnects() {
		byte[] event = "data: {\"loading\":false}\n\n".getBytes(StandardCharsets.US_ASCII);
		CountDownLatch cancelled = new CountDownLatch(1);
		InputStream input = new InputStream() {

			private boolean sent;

			@Override
			public int read() {
				throw new UnsupportedOperationException();
			}

			@Override
			public int read(byte[] buffer, int offset, int length) throws IOException {
				if (!sent) {
					sent = true;
					System.arraycopy(event, 0, buffer, offset, event.length);
					return event.length;
				}

				try {
					cancelled.await();
				} catch (InterruptedException stopped) {
					Thread.currentThread().interrupt();
				}
				throw new IOException("Upstream closed");
			}

			@Override
			public void close() {
				cancelled.countDown();
			}
		};
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		ServletOutputStream output = new ServletOutputStream() {

			@Override
			public void write(int value) {
				throw new UnsupportedOperationException();
			}

			@Override
			public void write(byte[] buffer, int offset, int length) throws IOException {
				if (buffer[offset] == ':') {
					if (bytes.size() != 0) {
						throw new IOException("Client closed");
					}

					return;
				}

				bytes.write(buffer, offset, length);
			}

			@Override
			public boolean isReady() {
				return true;
			}

			@Override
			public void setWriteListener(WriteListener listener) {
			}
		};
		MockHttpServletResponse response = new MockHttpServletResponse() {

			@Override
			public ServletOutputStream getOutputStream() {
				return output;
			}
		};
		AtomicBoolean disconnected = new AtomicBoolean();
		assertTimeoutPreemptively(Duration.ofSeconds(3), () -> ServletEventStream.relay(input, response, disconnected, Duration.ofMillis(35)));
		assertThat(bytes.toByteArray()).isEqualTo(event);
		assertThat(disconnected).isTrue();
		assertThat(cancelled.getCount()).isZero();
	}
}
