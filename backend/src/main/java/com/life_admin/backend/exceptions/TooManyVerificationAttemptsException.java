package com.life_admin.backend.exceptions;

public class TooManyVerificationAttemptsException extends RuntimeException {
	public TooManyVerificationAttemptsException(long l) {
		super("Too many verification requests from this ip, pls wait " + l + " mins before making another attempt");
	}
}
