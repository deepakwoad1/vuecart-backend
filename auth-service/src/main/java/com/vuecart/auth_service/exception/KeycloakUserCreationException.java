package com.vuecart.auth_service.exception;

import org.springframework.http.HttpStatus;

public class KeycloakUserCreationException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public KeycloakUserCreationException(String message, Throwable cause) {
		super("Authentication service unavailable", HttpStatus.INTERNAL_SERVER_ERROR, "AUTH-500", cause);
	}
}
