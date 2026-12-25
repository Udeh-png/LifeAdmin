package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

@Data
public class BusinessRegistrationRequest {
	@NonNull
	private String email;
	@NonNull
	private String name;
	@NonNull
	private String password;
	@NonNull
	private String phoneNumber;
	@NonNull
	private String urlSlug;
	@NonNull
	private String category;
	@NonNull
	@NotEmpty
	private List<ServiceRequest> services;
	@NonNull
	@Valid
	private LocationRequest location;
	@NonNull
	private Map<DayOfWeek, BusinessAccount.@Valid DayHours> workHours;
	
	@Data
	@NoArgsConstructor
	@RequiredArgsConstructor
	public static class LocationRequest {
		@NonNull
		@NotEmpty
		@NotBlank
		private String country;
		
		@NonNull
		@NotEmpty
		@NotBlank
		private String state;
		
		@NonNull
		@NotEmpty
		@NotBlank
		private String city;
		private String area;
		private String address;
		private String postalCode;
	}
	
	@Data
	public static class ServiceRequest {
		@NonNull
		@NotEmpty
		@NotBlank
		private String name;
		@NonNull
		private Long durationMins;
		
		private List<BusinessAccount.@Valid ExtraInfo> extraInfo;
		
		private Map<DayOfWeek, BusinessAccount.@Valid DayHours> workHours;
	}
}