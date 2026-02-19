package com.vuecart.payment_service.exception;

import org.springframework.http.HttpStatus;

public class PaymentTimeoutException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public PaymentTimeoutException(String message) {
		super(message, HttpStatus.REQUEST_TIMEOUT, "PAY-408");
	}
}
