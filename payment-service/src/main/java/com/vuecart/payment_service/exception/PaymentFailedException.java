package com.vuecart.payment_service.exception;

import org.springframework.http.HttpStatus;

public class PaymentFailedException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public PaymentFailedException(String message) {
		super(message, HttpStatus.BAD_REQUEST, "PAY-400");
	}
}
