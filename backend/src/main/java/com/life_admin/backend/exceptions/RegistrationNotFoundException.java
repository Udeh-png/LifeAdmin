package com.life_admin.backend.exceptions;

public class RegistrationNotFoundException extends RuntimeException{
	public RegistrationNotFoundException(String emailAddress) {
		super("No pending registration found for: "+ emailAddress);
	}
}
