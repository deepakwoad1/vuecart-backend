package com.vuecart.auth_service.exception;

import org.springframework.http.HttpStatus;

public class UserCreationException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public UserCreationException(String message, Throwable cause) {
		super(message, HttpStatus.INTERNAL_SERVER_ERROR, "USER-500", cause);
	}
}
