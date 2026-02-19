package com.vuecart.order_service.exception;

import org.springframework.http.HttpStatus;

public class ProductNotFoundException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public ProductNotFoundException(Long productId) {
		super("Product not found: " + productId, HttpStatus.BAD_REQUEST, "ORDER-400");
	}
}
