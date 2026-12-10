package com.life_admin.backend.DTOs.response;

import com.life_admin.backend.models.BusinessAccount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BusinessResponse {
	private String id;
	private String name;
	private String email;
	private String category;
	private BusinessAccount.Location location;
	private Map<DayOfWeek, BusinessAccount.DayHours> workHours;
	private List<BusinessAccount.Service> services;
	
	public BusinessResponse (BusinessAccount b) {
		this.email = b.getEmail();
		this.id = b.getId();
		this.name = b.getName();
		this.category = b.getCategory();
		this.location = b.getLocation();
		this.workHours = b.getWorkHours();
		this.services = b.getServices();
	}
}
