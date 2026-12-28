package com.hhrcore.api_spring.config;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import static org.assertj.core.api.Assertions.*;

class NodeApiPropertiesTests {

	@Test
	void bindsTypedConnectionSettings() {
		new ApplicationContextRunner().withUserConfiguration(PropertiesConfiguration.class)
				.withPropertyValues("api.node.base-url=http://node.internal:3000", "api.node.connect-timeout=2s", "api.node.request-timeout=7s")
				.run(context -> {
					assertThat(context).hasNotFailed();
					assertThat(context.getBean(NodeApiProperties.class).requestTimeout()).isEqualTo(Duration.ofSeconds(7));
				});
	}

	@Test
	void failsStartupWithoutRequiredUrl() {
		new ApplicationContextRunner().withUserConfiguration(PropertiesConfiguration.class).withPropertyValues("api.node.connect-timeout=2s", "api.node.request-timeout=7s")
				.run(context -> assertThat(context).hasFailed());
	}

	@Test
	void rejectsInvalidUrlsAndTimeouts() {
		for (String url : List.of("ftp://node", "/relative", "http://user:password@node", "http://node?token=secret", "http://node#fragment")) {
			assertThatIllegalArgumentException().isThrownBy(() -> new NodeApiProperties(URI.create(url), Duration.ofSeconds(1), Duration.ofSeconds(1)));
		}
		assertThatIllegalArgumentException().isThrownBy(() -> new NodeApiProperties(URI.create("http://node"), Duration.ZERO, Duration.ofSeconds(1)));
	}

	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(NodeApiProperties.class)
	static class PropertiesConfiguration {
	}
}
