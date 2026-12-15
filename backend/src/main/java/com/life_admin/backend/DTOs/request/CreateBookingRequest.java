package com.life_admin.backend.DTOs.request;

import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
public class CreateBookingRequest {
	@NonNull
	private String businessId;
	@NonNull
	private String serviceId;
	@NonNull
	private LocalDateTime appointmentStartTime;
	@NonNull
	private ZoneId userZoneId;
	
	private Map<String, String> extraInfo;
}
