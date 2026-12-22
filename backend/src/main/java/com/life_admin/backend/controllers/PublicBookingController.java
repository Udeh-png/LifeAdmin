package com.life_admin.backend.controllers;

import com.life_admin.backend.DTOs.request.CreateBookingRequest;
import com.life_admin.backend.DTOs.response.CreateBookingResponse;
import com.life_admin.backend.services.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/booking")
public class PublicBookingController {
	
	private final BookingService bookingService;
	
	public PublicBookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}
	
	@PostMapping("/create")
	ResponseEntity<?> createGuestBooking (@RequestBody CreateBookingRequest request) {
		CreateBookingResponse createBookingResponse = bookingService.createGuestBooking(request);
		
		return ResponseEntity.noContent().build();
	}
}
