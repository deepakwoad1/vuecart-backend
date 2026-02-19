package com.vuecart.auth_service.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public UserAlreadyExistsException(String email) {
		super("User already exists with email: " + email, HttpStatus.BAD_REQUEST, "AUTH-001");
	}
}
