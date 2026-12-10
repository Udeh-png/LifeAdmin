package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.utils.OptionalString;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddServicesRequest {
	@NotEmpty
	@NotBlank
	private String serviceName;
	
	@NotNull
	private Long serviceDuration;
	
	private Map<DayOfWeek, BusinessAccount.DayHours> workHours;
}
