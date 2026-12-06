package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.ZoneId;

@Data
public class UpdateWorkHoursRequest {
	
	@NotEmpty
	private BusinessAccount.WorkTime workTime;
	
	@NotEmpty
	String serviceId;
}
