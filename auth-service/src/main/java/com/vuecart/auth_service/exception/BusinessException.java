package com.vuecart.auth_service.exception;

import org.springframework.http.HttpStatus;

public abstract class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final HttpStatus status;
	private final String errorCode;

	protected BusinessException(String message, HttpStatus status, String errorCode) {
		super(message);
		this.status = status;
		this.errorCode = errorCode;
	}

	protected BusinessException(String message, HttpStatus status, String errorCode, Throwable cause) {
		super(message, cause);
		this.status = status;
		this.errorCode = errorCode;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public String getErrorCode() {
		return errorCode;
	}
}
