package com.life_admin.backend.exceptions;

public class OtpRequestCooldownException extends RuntimeException {
	public OtpRequestCooldownException(Long secondsToWait) {
		super("Please wait " + secondsToWait + " seconds before requesting a new verification code.");
	}
}
