package com.life_admin.backend.controllers;

import com.life_admin.backend.DTOs.request.*;
import com.life_admin.backend.security.MyUserDetails;
import com.life_admin.backend.services.BusinessAccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/business-account")
public class BusinessAccountController {
	
	@Autowired
	private BusinessAccountService businessAccountService;
	
	@PostMapping("/add-service")
	@PreAuthorize("hasAuthority('BUSINESS')")
	ResponseEntity<?> addService(@RequestBody @Valid AddServicesRequest service, @AuthenticationPrincipal MyUserDetails userDetails) {
		businessAccountService.addService(service, userDetails);
		
		return ResponseEntity.noContent().build();
	}
	
	@PutMapping("/profile")
	ResponseEntity<?> profileSetting(@RequestBody @Valid ProfileSettingRequest req, @AuthenticationPrincipal MyUserDetails userDetails) {
		
		businessAccountService.profileSetting(req, userDetails);
		return ResponseEntity.noContent().build();
	}
	
	@PutMapping("/update-service")
	ResponseEntity<?> updateService(@RequestBody @Valid UpdateServiceRequest req, @AuthenticationPrincipal MyUserDetails userDetails) {
		businessAccountService.updateService(req, userDetails);
		
		return ResponseEntity.noContent().build();
	}
	
	@PutMapping("/hours")
	ResponseEntity<?> updateHours(@RequestBody @Valid UpdateWorkHoursRequest req,
	                              @AuthenticationPrincipal MyUserDetails userDetails) {
		businessAccountService.updateWorkHours(userDetails, req);
		return ResponseEntity.noContent().build();
	}
	
	@PostMapping("/extra-info")
	ResponseEntity<?> addExtraInfo (@RequestBody @Valid AddExtraInfoRequest req,
	                                @AuthenticationPrincipal MyUserDetails userDetails) {
		businessAccountService.addExtraQuestion(req, userDetails);
		
		return ResponseEntity.noContent().build();
	}
}
