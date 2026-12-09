package com.life_admin.backend.controllers;

import com.life_admin.backend.DTOs.response.BusinessResponse;
import com.life_admin.backend.services.BusinessService;

import com.life_admin.backend.utils.Interval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/businesses")
public class BusinessController {
	
	private record AvailableSlotsRequests (String serviceId, LocalDate date) {}
	
	@Autowired
	BusinessService businessService;
	
	@GetMapping("/search")
	ResponseEntity<?> search(
			@RequestParam(required = false) String name,
			@RequestParam(required = false) String category,
			@RequestParam(required = false) String country,
			@RequestParam(required = false) String state,
			@RequestParam(required = false) String area,
			@RequestParam(required = false) List<String> services,
			@RequestParam(defaultValue = "AND") String operator
	) {
		List<BusinessResponse> businesses = businessService.search(name, category, country, state, area, services, operator);
		
		return ResponseEntity.ok(Map.of("businesses", businesses));
	}
	
	@GetMapping("/{id}")
	ResponseEntity<?> findWithId(@PathVariable String id) {
		BusinessResponse business = businessService.findWithId(id);
		return ResponseEntity.ok(business);
	}
	
	@GetMapping("/{businessId}/available-slots")
	ResponseEntity<?> getAvailableSlots (
			@PathVariable String businessId,
			@RequestParam String serviceId,
			@RequestParam LocalDate date
	) {
		List<Interval> list = businessService.getAvailableSlots(businessId, serviceId, date);
		
		return ResponseEntity.ok(list);
	}
}
