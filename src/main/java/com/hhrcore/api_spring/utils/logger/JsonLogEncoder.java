package com.hhrcore.api_spring.utils.logger;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.encoder.EncoderBase;
import org.slf4j.event.KeyValuePair;
import tools.jackson.databind.ObjectMapper;

/**
 * Encoder for the shared JSON log format
 *
 * @author HattoriHanzo-Ronin
 */
public class JsonLogEncoder extends EncoderBase<ILoggingEvent> {

	private static final DateTimeFormatter TIMESTAMP_FORMAT = new DateTimeFormatterBuilder().appendInstant(3).toFormatter();
	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Override
	public byte[] headerBytes() {
		return null;
	}

	@Override
	public byte[] encode(ILoggingEvent event) {
		Map<String, Object> record = new LinkedHashMap<>();
		String loggerName = event.getLoggerName();
		record.put("timestamp", JsonLogEncoder.TIMESTAMP_FORMAT.format(event.getInstant()));
		record.put("level", event.getLevel().toString().toLowerCase(Locale.ROOT));
		record.put("service", "api-spring");
		record.put("source", loggerName.substring(loggerName.lastIndexOf('.') + 1));
		record.put("message", event.getFormattedMessage());

		for (KeyValuePair pair : event.getKeyValuePairs()) {
			if ("event".equals(pair.key) || "context".equals(pair.key)) {
				record.put(pair.key, pair.value);
			}
		}

		return (JsonLogEncoder.MAPPER.writeValueAsString(record) + "\n").getBytes(StandardCharsets.UTF_8);
	}

	@Override
	public byte[] footerBytes() {
		return null;
	}
}
