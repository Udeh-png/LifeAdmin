package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.DayOfWeek;
import java.util.Map;

@Data
public class UpdateWorkHoursRequest {
	
	@NotEmpty
	private Map<DayOfWeek, BusinessAccount.DayHours> workTime;
	
	@NotEmpty
	String serviceId;
}
