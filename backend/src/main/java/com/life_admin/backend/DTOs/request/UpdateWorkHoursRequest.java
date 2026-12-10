package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.utils.OptionalString;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.DayOfWeek;
import java.util.Map;

@Data
public class UpdateWorkHoursRequest {
	
	@NotEmpty
	private Map<DayOfWeek, BusinessAccount.DayHours> workHours;
	
	@OptionalString
	private String serviceId;
}
