package com.life_admin.backend.services;

import com.ibm.icu.util.TimeZone;
import com.life_admin.backend.DTOs.request.BusinessRegistrationRequest;
import com.life_admin.backend.DTOs.request.LoginRequest;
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
import com.life_admin.backend.utils.CountryCodeResolver;
import com.resend.core.exception.ResendException;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.*;

@Service
public class AuthService {
	
	private final JwtService jwtService;
	private final AuthenticationManager authManager;
	private final UserRepository userRepo;
	private final BusinessAccountRepo businessRepo;
	private final BCryptPasswordEncoder encoder;
	private final RegistrationRedisService registrationRedisService;
	private final OtpService otpService;
	private final OtpRedisService otpRedisService;
	private final MultizoneDatasetService multizoneService;
	
	public AuthService(JwtService jwtService, AuthenticationManager authManager,
	                   UserRepository userRepo, BusinessAccountRepo businessRepo, BCryptPasswordEncoder encoder,
	                   RegistrationRedisService registrationRedisService, OtpService otpService,
	                   OtpRedisService otpRedisService, MultizoneDatasetService multizoneService) {
		this.jwtService = jwtService;
		this.authManager = authManager;
		this.userRepo = userRepo;
		this.businessRepo = businessRepo;
		this.encoder = encoder;
		this.registrationRedisService = registrationRedisService;
		this.otpService = otpService;
		this.otpRedisService = otpRedisService;
		this.multizoneService = multizoneService;
	}
	
	public void registerBusiness(BusinessRegistrationRequest regReq) throws ResendException {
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
		BusinessRegistrationRequest businessInfo = registrationRedisService.getData(emailAddress);
		
		if (businessInfo == null) throw new RegistrationNotFoundException(emailAddress);
		
		String storedOtpHash = otpRedisService.getStoredOtpHash(emailAddress);
		
		otpService.verifyOtp(rawOtp, storedOtpHash, emailAddress);
		
		BusinessAccount business = getBusinessAccount(businessInfo);
		
		String countryCode = CountryCodeResolver.toIsoCode(businessInfo.getLocation().getCountry());
		String[] ids = TimeZone.getAvailableIDs(countryCode);
		
		if (ids.length == 1)
			business.getLocation().setZoneId(ZoneId.of(ids[0]));
		else if (ids.length > 1) {
			String key = businessInfo.getLocation().getCountry().toLowerCase() + ":" + businessInfo.getLocation().getState().toLowerCase();
			business.getLocation().setZoneId(ZoneId.of(multizoneService.getTimezoneMap().get(key)));
		}
		businessRepo.insert(business);
		
		otpRedisService.deleteKey(emailAddress);
		otpService.deleteKeys(emailAddress);
		registrationRedisService.deleteKey(emailAddress);
	}
	
	private static BusinessAccount getBusinessAccount(BusinessRegistrationRequest businessInfo) {
		BusinessAccount business = new BusinessAccount();
		business.setEmail(businessInfo.getEmail());
		business.setPassword(businessInfo.getPassword());
		business.setName(businessInfo.getName());
		business.setCategory(businessInfo.getCategory());
		business.setLocation(new BusinessAccount.Location(
				businessInfo.getLocation().getCountry(),
				businessInfo.getLocation().getState(),
				businessInfo.getLocation().getCity(),
				businessInfo.getLocation().getArea(),
				businessInfo.getLocation().getAddress(),
				businessInfo.getLocation().getPostalCode(),
				null
		));
		business.setWorkHours(businessInfo.getWorkHours());
		business.setUrlSlug(businessInfo.getUrlSlug().trim().toLowerCase());
		
		List<BusinessAccount.Service> services = new ArrayList<>();
		
		businessInfo.getServices().forEach(s -> services.add(new BusinessAccount.Service(
				UUID.randomUUID().toString(),
				s.getName(),
				s.getDurationMins(),
				s.getExtraInfo(),
				s.getWorkHours()
		)));
		
		business.setServices(services);
		
		return business;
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
