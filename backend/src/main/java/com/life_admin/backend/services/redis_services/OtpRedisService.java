package com.life_admin.backend.services.redis_services;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class OtpRedisService {
	private final RedisTemplate<String, Object> redis;
	private static final Duration TTL = Duration.ofMinutes(5);
	
	public OtpRedisService(RedisTemplate<String, Object> redis) {
		this.redis = redis;
	}
	
	public void save (String emailAddress, String otpHash) {
		redis.opsForValue().set(key(emailAddress), otpHash, TTL);
	}
	
	public String getStoredOtpHash (String emailAddress) {
		return (String) redis.opsForValue().get(key(emailAddress));
	}
	
	public boolean hasKey (String emailAddress) {
		return (redis.hasKey(key(emailAddress)));
	}
	
	public void deleteKey (String emailAddress) {
		redis.delete(key(emailAddress));
	}
	
	private String key (String emailAddress) {
		return "otp:hash:" + emailAddress;
	}
}
