package com.life_admin.backend.services;

import com.life_admin.backend.DTOs.request.LoginRequest;
import com.life_admin.backend.DTOs.request.RegistrationRequest;
import com.life_admin.backend.enums.TokenRole;
import com.life_admin.backend.exceptions.EmailAlreadyExistsException;
import com.life_admin.backend.exceptions.InvalidTokenTypeException;
import com.life_admin.backend.exceptions.RegistrationNotFoundException;
import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.models.UserAccount;
import com.life_admin.backend.repositories.BusinessAccountRepo;
import com.life_admin.backend.repositories.UserRepository;
import com.life_admin.backend.security.MyUserDetails;
import com.life_admin.backend.services.redis_services.OtpRedisService;
import com.life_admin.backend.services.redis_services.RegistrationRedisService;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import io.jsonwebtoken.Claims;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service()
public class AuthService {
	
	private final JwtService jwtService;
	private final AuthenticationManager authManager;
	private final UserRepository userRepo;
	private final BusinessAccountRepo businessRepo;
	private final BCryptPasswordEncoder encoder;
	private final RegistrationRedisService registrationRedisService;
	private final OtpService otpService;
	private final OtpRedisService otpRedisService;
	
	public AuthService(JwtService jwtService, AuthenticationManager authManager,
	                   UserRepository userRepo, BusinessAccountRepo businessRepo, BCryptPasswordEncoder encoder,
	                   RegistrationRedisService registrationRedisService, OtpService otpService,
	                   OtpRedisService otpRedisService) {
		this.jwtService = jwtService;
		this.authManager = authManager;
		this.userRepo = userRepo;
		this.businessRepo = businessRepo;
		this.encoder = encoder;
		this.registrationRedisService = registrationRedisService;
		this.otpService = otpService;
		this.otpRedisService = otpRedisService;
	}
	
	public void register(RegistrationRequest regReq) throws ResendException {
		boolean emailExists = userRepo.existsByEmail(regReq.getEmail());
		
		if (emailExists)
			throw new EmailAlreadyExistsException();
		
		regReq.setPassword(encoder.encode(regReq.getPassword()));
		String emailAddress = regReq.getEmail();
		
		registrationRedisService.saveIfAbsent(emailAddress, regReq);
		
		String otp = otpService.generateOtp();
		String otpHash = otpService.hashOtp(otp);
		
		otpRedisService.save(emailAddress, otpHash);
		
		otpService.sendOtp(emailAddress, otp);
	}
	
	public void resend (String emailAddress) throws ResendException {
		if (!registrationRedisService.hasKey(emailAddress)) throw new RegistrationNotFoundException(emailAddress);
		
		String otp = otpService.generateOtp();
		String otpHash = otpService.hashOtp(otp);
		
		otpRedisService.save(emailAddress, otpHash);
		
		otpService.sendOtp(emailAddress, otp);
		
	}
	
	public void verifyOtp (String rawOtp, String emailAddress) {
		if (!registrationRedisService.hasKey(emailAddress)) throw new RegistrationNotFoundException(emailAddress);
		
		String storedOtpHash= otpRedisService.getStoredOtpHash(emailAddress);
		otpService.verifyOtp(rawOtp, storedOtpHash, emailAddress);
		
		otpRedisService.deleteKey(emailAddress);
		registrationRedisService.deleteKey(emailAddress);
	}
	
	public void registerBusiness() {
	
	}
	
	public String refreshAccessToken(String refreshToken) {
		String userEmail = jwtService.extractClaim(refreshToken, Claims::getSubject);
		String tokenType = jwtService.getTokenType(refreshToken);
		
		if (tokenType.equals(TokenRole.ACCESS_TOKEN.getName()))
			throw new InvalidTokenTypeException("You sent an access token instead of a refresh token");
		
		UserAccount user = userRepo.findByEmail(userEmail).orElse(null);
		if (user != null)
			return jwtService.generateToken(new MyUserDetails(user), TokenRole.ACCESS_TOKEN);
		
		BusinessAccount businessAccount = businessRepo.findByEmail(userEmail).orElse(null);
		if (businessAccount != null)
			return jwtService.generateToken(new MyUserDetails(businessAccount), TokenRole.ACCESS_TOKEN);
		
		throw new UsernameNotFoundException("Account was deleted or sum idk");
	}
	
	public Tokens logIn(LoginRequest loginRequest) {
		Authentication authentication = authManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						loginRequest.getIdentifier(),
						loginRequest.getPassword()
				)
		);
		MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
		
		assert userDetails != null;
		
		String accessToken = jwtService.generateToken(userDetails, TokenRole.ACCESS_TOKEN);
		String refreshToken = jwtService.generateToken(userDetails, TokenRole.REFRESH_TOKEN);
		
		return new Tokens(accessToken, refreshToken);
	}
	
	public record Tokens(String accessToken, String refreshToken) {
	
	}
}
