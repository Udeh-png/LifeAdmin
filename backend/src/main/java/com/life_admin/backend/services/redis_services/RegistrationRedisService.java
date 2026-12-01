package com.life_admin.backend.services.redis_services;

import com.life_admin.backend.DTOs.request.RegistrationRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RegistrationRedisService {
	private final RedisTemplate<String, Object> redis;
	private static final Duration TTL =  Duration.ofMinutes(30);
	
	public RegistrationRedisService(RedisTemplate<String, Object> redis) {
		this.redis = redis;
	}
	
	public void save (String emailAddress, RegistrationRequest request) {
		redis.opsForValue().set(key(emailAddress), request, TTL);
	}
	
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
