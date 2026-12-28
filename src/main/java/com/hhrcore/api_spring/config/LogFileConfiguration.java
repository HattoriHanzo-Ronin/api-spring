package com.hhrcore.api_spring.config;

import java.io.IOException;
import java.nio.file.Files;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.spi.FilterReply;
import com.hhrcore.api_spring.utils.logger.JsonLogEncoder;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application log file configuration
 *
 * @author HattoriHanzo-Ronin
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(LogFileProperties.class)
class LogFileConfiguration {

	@Bean(destroyMethod = "close")
	AutoCloseable applicationLogFile(LogFileProperties properties) throws IOException {
		Files.createDirectories(properties.directory());
		Logger logger = (Logger) LoggerFactory.getLogger("com.hhrcore.api_spring");
		RollingFileAppender<ILoggingEvent> appender = new RollingFileAppender<>();
		appender.setName("APPLICATION_JSON_FILE");
		appender.setContext(logger.getLoggerContext());
		appender.addFilter(new Filter<>() {

			@Override
			public FilterReply decide(ILoggingEvent event) {
				if (event.getKeyValuePairs() != null
						&& event.getKeyValuePairs().stream().anyMatch(pair -> "event".equals(pair.key) && pair.value instanceof String name && !name.isBlank())) {
					return FilterReply.NEUTRAL;
				}

				return FilterReply.DENY;
			}
		});

		JsonLogEncoder encoder = new JsonLogEncoder();
		encoder.setContext(logger.getLoggerContext());
		encoder.start();
		appender.setEncoder(encoder);

		TimeBasedRollingPolicy<ILoggingEvent> rolling = new TimeBasedRollingPolicy<>();
		rolling.setContext(logger.getLoggerContext());
		rolling.setParent(appender);
		rolling.setFileNamePattern(properties.directory().toAbsolutePath().resolve("%d{yyyy-MM,aux,UTC}").resolve("%d{yyyy-MM-dd,UTC}.log").toString().replace('\\', '/'));
		rolling.setMaxHistory(properties.retentionDays());
		rolling.setCleanHistoryOnStart(true);
		rolling.start();
		appender.setRollingPolicy(rolling);
		appender.start();
		if (!appender.isStarted()) {
			appender.stop();
			rolling.stop();
			encoder.stop();
			throw new IllegalStateException("Could not start the application log file appender");
		}

		logger.addAppender(appender);
		return () -> {
			logger.detachAppender(appender);
			appender.stop();
			encoder.stop();
		};
	}
}
