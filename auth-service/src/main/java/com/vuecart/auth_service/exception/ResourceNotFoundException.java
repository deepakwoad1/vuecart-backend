package com.vuecart.auth_service.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public ResourceNotFoundException(String message) {
		super(message, HttpStatus.NOT_FOUND, "COMMON-404");
	}
}
