package com.life_admin.backend.exceptions;

public class TooManyVerificationAttemptsException extends RuntimeException {
	public TooManyVerificationAttemptsException(long timeLeftMins) {
		super("Too many verification requests from this ip, pls wait " + timeLeftMins + " mins before making another attempt");
	}
}
