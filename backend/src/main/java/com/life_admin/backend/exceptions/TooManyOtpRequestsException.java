package com.life_admin.backend.exceptions;

public class TooManyOtpRequestsException extends RuntimeException{
	public TooManyOtpRequestsException(Long minsLeft) {
		super("Too many verification attempts. Please wait " + minsLeft + "mins and try again.");
	}
}
