package com.life_admin.backend.exceptions;

public class OtpMissMatchException extends RuntimeException{
	public OtpMissMatchException() {
		super("That verification code doesn't match. Please check the code and try again.");
	}
}
