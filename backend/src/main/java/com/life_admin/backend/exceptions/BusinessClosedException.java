package com.life_admin.backend.exceptions;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Locale;

public class BusinessClosedException extends RuntimeException {
	public BusinessClosedException(LocalTime openTime, LocalTime closeTime, ZoneId businessZone) {
		super("This business closed at this time. Please schedule an appointment during working hours (" +
				openTime + " - " + closeTime + " " + businessZone.getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ").");
	
	}
	
	public BusinessClosedException(String message) {
		super(message);
	}
}
