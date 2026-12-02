package com.life_admin.backend.configurations;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import io.lettuce.core.codec.RedisCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
	@Bean
	RedisTemplate<String, Object> redisTemplate (RedisConnectionFactory factory) {
		RedisTemplate<String, Object> template = new RedisTemplate<>();
		template.setConnectionFactory(factory);
		
		StringRedisSerializer serializer = new StringRedisSerializer();
		GenericJacksonJsonRedisSerializer jsonSerializer = GenericJacksonJsonRedisSerializer.builder().enableUnsafeDefaultTyping().build();
		
		template.setKeySerializer(serializer);
		template.setHashKeySerializer(serializer);
		template.setValueSerializer(jsonSerializer);
		template.setHashValueSerializer(jsonSerializer);
		
		template.afterPropertiesSet();
		
		
		return template;
	}
	
	@Bean
	StatefulRedisConnection<byte[], byte[]> redisConnection (RedisClient redisClient) {
		return redisClient.connect(
				RedisCodec.of(ByteArrayCodec.INSTANCE, ByteArrayCodec.INSTANCE)
		);
	}
	
	@Bean
	RedisClient redisClient (
			@Value("${spring.data.redis.host}") String host,
			@Value("${spring.data.redis.port}") int port,
			@Value("${spring.data.redis.password}") String password) {
		return RedisClient.create(RedisURI.Builder.redis(host, port).withAuthentication("default", password).withSsl(true).build());
	}
}
