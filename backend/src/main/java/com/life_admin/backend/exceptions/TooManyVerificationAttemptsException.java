package com.life_admin.backend.exceptions;

import java.util.concurrent.TimeUnit;

public class TooManyVerificationAttemptsException extends RuntimeException {
	public TooManyVerificationAttemptsException(long timeLeft, TimeUnit timeUnit) {
		super("Too many verification attempts, pls wait %d %s before making another attempt".formatted(
				timeLeft,
				timeUnit.equals(TimeUnit.SECONDS) ?
						(timeLeft > 1 ? "seconds" : "second") :
						(timeLeft > 1 ? "minutes" : "minute")
		));
		
	}
}
