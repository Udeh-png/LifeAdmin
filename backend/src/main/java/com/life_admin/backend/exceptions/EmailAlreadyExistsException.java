package com.life_admin.backend.exceptions;

public class EmailAlreadyExistsException extends RuntimeException{
	public EmailAlreadyExistsException() {
		super("That email is already linked to an account. Try logging in or resetting your password");
	}
}
