package com.vuecart.payment_service.controller;

import com.vuecart.payment_service.dto.PaymentRequest;
import com.vuecart.payment_service.dto.PaymentResponse;
import com.vuecart.payment_service.exception.InvalidRequestException;
import com.vuecart.payment_service.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) {
            throw new InvalidRequestException("Unauthorized request");
        }

        PaymentResponse response =
                paymentService.createPayment(request, jwt.getSubject());

        return ResponseEntity.ok(response);
    }
}
