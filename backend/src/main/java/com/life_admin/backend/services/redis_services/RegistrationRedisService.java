package com.life_admin.backend.services.redis_services;

import com.life_admin.backend.DTOs.request.RegistrationRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Function;

@Service
public class RegistrationRedisService {
	private final RedisTemplate<String, Object> redis;
	private static final Duration TTL =  Duration.ofMinutes(30);
	
	public RegistrationRedisService(RedisTemplate<String, Object> redis) {
		this.redis = redis;
	}
	
	public void saveIfAbsent (String emailAddress, Object request) {
		redis.opsForValue().setIfAbsent(key(emailAddress), request, TTL);
	}
	
	@SuppressWarnings("unchecked")
	public <R> R getData (String emailAddress) {
		return (R) redis.opsForValue().get(key(emailAddress));
	}
	
	@SuppressWarnings("BooleanMethodIsAlwaysInverted")
	public boolean hasKey (String emailAddress) {
		return (redis.hasKey(key(emailAddress)));
	}
	
	public void deleteKey (String emailAddress) {
		redis.delete(key(emailAddress));
	}
	
	private String key (String emailAddress) {
		return "user:data:" + emailAddress;
	}
}
