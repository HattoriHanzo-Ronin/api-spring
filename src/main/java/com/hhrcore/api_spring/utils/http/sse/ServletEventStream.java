package com.hhrcore.api_spring.utils.http.sse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet relay for server-sent events
 *
 * @author HattoriHanzo-Ronin
 */
public final class ServletEventStream {

	private static final Duration KEEP_ALIVE_INTERVAL = Duration.ofSeconds(10);
	private static final byte[] KEEP_ALIVE = ": keep-alive\n\n".getBytes(StandardCharsets.US_ASCII);

	private ServletEventStream() {
	}

	/**
	 * Relays SSE bytes and checks the downstream connection during idle periods
	 *
	 * @param input Upstream response body
	 * @param response Client response
	 * @param disconnected Whether the client connection has closed
	 * @throws IOException When upstream reading fails while the client is connected
	 */
	public static void relay(InputStream input, HttpServletResponse response, AtomicBoolean disconnected) throws IOException {
		ServletEventStream.relay(input, response, disconnected, ServletEventStream.KEEP_ALIVE_INTERVAL);
	}

	static void relay(InputStream input, HttpServletResponse response, AtomicBoolean disconnected, Duration interval) throws IOException {
		ServletOutputStream output;
		try {
			output = response.getOutputStream();
			response.flushBuffer();
		} catch (IOException closed) {
			return;
		}

		Relay relay = new Relay(input, output, disconnected);
		Thread keepAlive = Thread.startVirtualThread(() -> relay.keepAlive(interval));
		try {
			relay.copy();
		} finally {
			relay.stopped.set(true);
			keepAlive.interrupt();
		}
	}

	private static final class Relay {

		private final InputStream input;
		private final ServletOutputStream output;
		private final AtomicBoolean disconnected;
		private final AtomicBoolean stopped = new AtomicBoolean();
		private boolean eventBoundary = true;
		private boolean previousLineFeed = true;
		private long lastWrite = System.nanoTime();

		private Relay(InputStream input, ServletOutputStream output, AtomicBoolean disconnected) {
			this.input = input;
			this.output = output;
			this.disconnected = disconnected;
		}

		private void copy() throws IOException {
			try {
				byte[] data = new byte[8192];
				int count;
				while (!disconnected.get() && (count = input.read(data)) != -1) {
					if (!write(data, count)) {
						return;
					}
				}
			} catch (IOException failure) {
				if (!disconnected.get()) {
					throw failure;
				}
			}
		}

		private synchronized boolean write(byte[] data, int count) {
			try {
				output.write(data, 0, count);
				output.flush();
			} catch (IOException closed) {
				disconnected.set(true);
				return false;
			}

			for (int index = 0; index < count; index++) {
				if (data[index] == '\r') {
					continue;
				}

				boolean lineFeed = data[index] == '\n';
				eventBoundary = previousLineFeed && lineFeed;
				previousLineFeed = lineFeed;
			}

			lastWrite = System.nanoTime();
			return true;
		}

		private void keepAlive(Duration interval) {
			try {
				while (!stopped.get() && !disconnected.get()) {
					Thread.sleep(interval);
					pulse(interval.toNanos());
				}
			} catch (InterruptedException stopped) {
				Thread.currentThread().interrupt();
			} catch (IOException closed) {
				disconnected.set(true);
				try {
					input.close();
				} catch (IOException ignored) {
				}
			}
		}

		private synchronized void pulse(long intervalNanos) throws IOException {
			if (!stopped.get() && !disconnected.get() && eventBoundary && System.nanoTime() - lastWrite >= intervalNanos) {
				output.write(ServletEventStream.KEEP_ALIVE);
				output.flush();
				lastWrite = System.nanoTime();
			}
		}
	}
}
