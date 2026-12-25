package com.life_admin.backend.models;

import com.life_admin.backend.enums.ExtraInfoType;
import com.life_admin.backend.exceptions.InvalidWorkHoursException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@RequiredArgsConstructor
@Document("businesses")
public class BusinessAccount {
	@Id
	private String id;
	@NonNull
	@Email
	private String email;
	@NonNull
	private String password;
	@NonNull
	private String name;
	@NonNull
	private String category;
	@NonNull
	@Valid
	private Location location;
	@NonNull
	@Valid
	private List<Service> services;
	@NonNull
	@Valid
	private Map<DayOfWeek, DayHours> workHours;
	@NonNull
	private String urlSlug;
	
	private String description;
	
	private List<Map<String, String>> socials;
	
	private boolean emailIsVerified;
	private boolean isPublished;
	
	private Long bookingSequence = 0L;
	private Long bookingWindowMins = 120L;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Service {
		@NonNull
		private String id;
		@NonNull
		@NotEmpty
		@NotBlank
		private String name;
		@NonNull
		private Long durationMins;
		
		private List<@Valid ExtraInfo> extraInfo;
		
		private Map<DayOfWeek, @Valid DayHours> workHours;
	}
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ExtraInfo {
		@NonNull
		@NotEmpty
		@NotBlank
		private String id;
		@NonNull
		@NotEmpty
		@NotBlank
		private ExtraInfoType type;
		@NonNull
		@NotEmpty
		@NotBlank
		private String label;
		private Boolean required;
	}
	
	@Data
	@AllArgsConstructor
	public static class DayHours {
		@NonNull
		@NotEmpty
		@NotBlank
		private String open;
		@NonNull
		@NotEmpty
		@NotBlank
		private String close;
		@Transient
		private final DayOfWeek dayOfWeek;
		
		public LocalTime openTime() {
			try {
				return LocalTime.parse(open);
			} catch (DateTimeParseException dtp) {
				throw new InvalidWorkHoursException(this.dayOfWeek + ": Invalid open time format");
			}
		}
		
		public LocalTime closeTime() {
			try {
				return LocalTime.parse(close);
			} catch (DateTimeParseException dtp) {
				throw new InvalidWorkHoursException(this.dayOfWeek + ": Invalid close time format");
			}
		}
	}
	
	@Data
	@AllArgsConstructor
	public static  class Location {
		@NonNull
		private String country;
		@NonNull
		private String state;
		@NonNull
		private String city;
		private String area;
		private String address;
		private String postalCode;
		private ZoneId zoneId;
	}
	
	public ZoneId zone() {
		return this.location.getZoneId();
	}
}
