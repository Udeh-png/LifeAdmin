package com.life_admin.backend.services;

import com.life_admin.backend.exceptions.OtpMissMatchException;
import com.life_admin.backend.exceptions.OtpRequestCooldownException;
import com.life_admin.backend.exceptions.TooManyOtpRequestsException;
import com.life_admin.backend.exceptions.TooManyVerificationAttemptsException;
import com.resend.core.exception.ResendException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Service
public class OtpService {
	private static final String HMAC_ALGO = "HmacSHA256";
	
	private static final long REQUEST_TTL = 30;
	private static final long REQUEST_BLOCK_TTL = 5;
	private static final long REQUEST_LIMIT = 3;
	
	private static final long ATTEMPTS_TTL = 30;
	private static final long ATTEMPTS_BLOCK_TTL = 10;
	private static final long ATTEMPTS_LIMIT = 5;
	
	
	private final SecretKeySpec secretKeySpec;
	private final RedisTemplate<String, Object> redis;
	private final OtpMailService otpMailService;
	
	
	public OtpService(@Value("${app.otp.secret.key}") String secretKey, RedisTemplate<String, Object> redis, OtpMailService otpMailService) {
		this.secretKeySpec = new SecretKeySpec(
				secretKey.getBytes(StandardCharsets.UTF_8),
				HMAC_ALGO
		);
		this.redis = redis;
		this.otpMailService = otpMailService;
	}
	
	public String generateOtp() {
		int otpTokenInt = new SecureRandom().nextInt(1_000_000);
		
		return String.format("%05d", otpTokenInt);
	}
	
	public void sendOtp(String emailAddress, String otpCode) throws ResendException {
		String requestKey = "otp:requests:" + emailAddress;
		String cooldownKey = "otp:cooldown:" + emailAddress;
		String requestBlockKey = "otp:request:block" + emailAddress;
		
		if (redis.hasKey(requestBlockKey))
			throw new TooManyOtpRequestsException(redis.getExpire(requestKey, TimeUnit.MINUTES));
		
		Boolean cooldownNotActive = redis.opsForValue().setIfAbsent(cooldownKey, 1, Duration.ofSeconds(30));
		
		if (Boolean.FALSE.equals(cooldownNotActive))
			// this is mainly to prevent accidental double clicks
			throw new OtpRequestCooldownException(redis.getExpire(cooldownKey));
		
		Long requestsCount = redis.opsForValue().increment(requestKey);
		
		if (redis.getExpire(requestKey) == -1)
			redis.expire(requestKey, Duration.ofMinutes(REQUEST_TTL));
		
		if (requestsCount > REQUEST_LIMIT)
			throw new TooManyOtpRequestsException(redis.getExpire(requestKey, TimeUnit.MINUTES));
		
		try {
			otpMailService.sendEmail(emailAddress, otpCode);
		} catch (ResendException e) {
			redis.opsForValue().decrement(requestKey);
			throw new ResendException(e.getMessage(), e.getCause());
		}
		
		if (requestsCount == REQUEST_LIMIT)
			redis.opsForValue().set(requestBlockKey, 1, Duration.ofMinutes(REQUEST_BLOCK_TTL));
	}
	
	public String hashOtp(String otp) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGO);
			mac.init(secretKeySpec);
			byte[] rawHmac = mac.doFinal(otp.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(rawHmac);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to hash OTP", e);
		}
	}
	
	public void verifyOtp(String rawOtp, String storedHash, String emailAddress) {
		String attemptsCountKey = "otp:attempts:count:" + emailAddress;
		String attemptsBlockKey = "otp:attempts:block" + emailAddress;
		
		if (redis.hasKey(attemptsBlockKey))
			throw new TooManyVerificationAttemptsException(redis.getExpire(attemptsBlockKey, TimeUnit.MINUTES), TimeUnit.MINUTES);
		
		Long verifyCount = redis.opsForValue().increment(attemptsCountKey);
		
		if (redis.getExpire(attemptsCountKey) == -1)
			redis.expire(attemptsCountKey, Duration.ofMinutes(ATTEMPTS_TTL));
		
		if (verifyCount > ATTEMPTS_LIMIT)
			throw new TooManyVerificationAttemptsException(redis.getExpire(attemptsBlockKey, TimeUnit.MINUTES), TimeUnit.MINUTES);
		
		String incomingHash = hashOtp(rawOtp);
		
		boolean matches = MessageDigest.isEqual(
				incomingHash.getBytes(StandardCharsets.UTF_8),
				storedHash.getBytes(StandardCharsets.UTF_8)
		);
		
		if (matches)
			return;
		
		if (verifyCount == ATTEMPTS_LIMIT)
			redis.opsForValue().set(attemptsBlockKey, 1,Duration.ofMinutes(ATTEMPTS_BLOCK_TTL));
		
		throw new OtpMissMatchException();
	}
	
	public void deleteKeys (String emailAddress) {
		redis.executePipelined(new SessionCallback<Object>() {
			@SuppressWarnings({"unchecked", "NullableProblems"})
			@Override
			public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException {
				operations.delete((K) ("otp:requests:" + emailAddress));
				operations.delete((K) ("otp:cooldown:" + emailAddress));
				operations.delete((K) ("otp:request:block" + emailAddress));
				operations.delete((K) ("otp:attempts:count:" + emailAddress));
				operations.delete((K) ("otp:attempts:block" + emailAddress));
				return null;
			}
		});
	}
}
