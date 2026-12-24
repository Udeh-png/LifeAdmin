package com.life_admin.backend.DTOs.request;

import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
public class CreateBookingRequest {
	private String fullName;
	private String emailAddress;
	private String mobileNumber;
	@NonNull
	private String businessId;
	@NonNull
	private String serviceId;
	@NonNull
	private LocalDateTime appointmentStartTime;
	
	private ZoneId userZoneId;
	@NonNull
	private Boolean reminderOptIn;
	
	private Map<String, String> extraInfo;
}
