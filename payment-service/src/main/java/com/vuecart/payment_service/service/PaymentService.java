package com.vuecart.payment_service.service;

import com.vuecart.payment_service.dto.LogRequest;
import com.vuecart.payment_service.dto.PaymentRequest;
import com.vuecart.payment_service.dto.PaymentResponse;
import com.vuecart.payment_service.entity.Payment;
import com.vuecart.payment_service.enums.PaymentStatus;
import com.vuecart.payment_service.exception.PaymentFailedException;
import com.vuecart.payment_service.exception.PaymentTimeoutException;
import com.vuecart.payment_service.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final AuthLogger authLogger;

	public PaymentService(PaymentRepository paymentRepository, AuthLogger authLogger) {
		this.paymentRepository = paymentRepository;
		this.authLogger = authLogger;
	}

	public PaymentResponse createPayment(PaymentRequest request, String userId) {

		Payment payment = new Payment();
		payment.setOrderId(request.orderId());
		payment.setUserId(userId);
		payment.setAmount(request.amount());
		payment.setMethod(request.method());
		payment.setCreatedAt(LocalDateTime.now());

		switch (request.method()) {

		// ❌ Business failure
		case "CARD_FAIL" -> {
			payment.setStatus(PaymentStatus.FAILED);
			paymentRepository.save(payment);

			safeLogFailure(payment, "Payment declined by card provider");

			throw new PaymentFailedException("Payment declined by card provider");
		}

		// ⏳ Technical timeout simulation
		case "CARD_SLOW" -> {
			simulateDelay();
			throw new PaymentTimeoutException("Payment gateway timeout");
		}

		// ✅ Success
		default -> payment.setStatus(PaymentStatus.SUCCESS);
		}

		paymentRepository.save(payment);

		safeLogSuccess(payment);

		return new PaymentResponse(payment.getId(), payment.getStatus());
	}

	private void simulateDelay() {
		try {
			Thread.sleep(7000);
		} catch (InterruptedException ignored) {
		}
	}

	private void safeLogSuccess(Payment payment) {
		try {
			authLogger.log(new LogRequest("PAYMENT", "PAYMENT_SUCCESS", "INFO", payment.getId().toString(),
					payment.getUserId(), null, "Payment completed successfully", Map.of("orderId", payment.getOrderId(),
							"amount", payment.getAmount(), "method", payment.getMethod())));
		} catch (Exception ignored) {
		}
	}

	private void safeLogFailure(Payment payment, String message) {
		try {
			authLogger.log(new LogRequest("PAYMENT", "PAYMENT_FAILED", "ERROR",
					payment.getId() != null ? payment.getId().toString() : null, payment.getUserId(), null, message,
					Map.of("orderId", payment.getOrderId(), "amount", payment.getAmount(), "method",
							payment.getMethod())));
		} catch (Exception ignored) {
		}
	}
}
