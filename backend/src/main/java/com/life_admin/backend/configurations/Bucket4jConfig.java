package com.life_admin.backend.configurations;

import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.Bucket4jLettuce;
import io.lettuce.core.api.StatefulRedisConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Configuration
public class Bucket4jConfig {
	
	@Bean
	ProxyManager<String> proxyManager (StatefulRedisConnection<byte[], byte[]> connection) {
		return Bucket4jLettuce.casBasedBuilder(connection)
				.expirationAfterWrite(
						ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofMinutes(0))
				).build().withMapper(s -> s.getBytes(StandardCharsets.UTF_8));
	}
}
