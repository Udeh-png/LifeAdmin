package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.enums.ExtraInfoType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

@Data
public class AddExtraInfoRequest {
	@NotNull
	@NonNull
	private String serviceId;
	
	@NotNull
	@NonNull
	private String id;
	
	@NotNull
	@NonNull
	private ExtraInfoType type;
	
	@NotNull
	@NonNull
	private String label;
	
	@NotNull
	@NonNull
	private Boolean required;
}
