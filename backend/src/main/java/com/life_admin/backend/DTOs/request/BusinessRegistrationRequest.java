package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import lombok.Data;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

@Data
public class BusinessRegistrationRequest {
	private String email;
	private String name;
	private String password;
	private String urlSlug;
	private String category;
	private String phoneNumber;
	private List<BusinessAccount.Service> services;
	private BusinessAccount.Location location;
	private Map<DayOfWeek, BusinessAccount.DayHours> workHours;
	
	public static class ServiceRequest {
		private String id;
		
		private String name;
		
		private Long duration;
	}
}