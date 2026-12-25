package com.life_admin.backend.DTOs.request;

import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.utils.OptionalString;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class ProfileSettingRequest {
	@OptionalString
	private String name;
	@OptionalString
	private String category;
	@OptionalString
	private String urlSlug;
	@OptionalString
	private String description;
	@OptionalString
	private String bookingWindowMins;
	
	private BusinessAccount.Location location;
	
	@Email
	private String email;
	
	@AssertTrue(message = "At least one field must be provided")
	private boolean isAtLeastOneFieldPresent() {
		return name != null || category != null || location != null || email != null || urlSlug != null || description != null|| bookingWindowMins != null;
	}
}
