package com.vuecart.auth_service.exception;

import org.springframework.http.HttpStatus;

public class InvalidRequestException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public InvalidRequestException(String message) {
		super(message, HttpStatus.BAD_REQUEST, "COMMON-001");
	}
}
