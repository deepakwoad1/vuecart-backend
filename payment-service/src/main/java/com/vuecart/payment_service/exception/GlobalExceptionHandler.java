package com.vuecart.payment_service.exception;

import java.time.LocalDateTime;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vuecart.payment_service.dto.LogRequest;
import com.vuecart.payment_service.service.AuthLogger;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private final AuthLogger authLogger;

	public GlobalExceptionHandler(AuthLogger authLogger) {
		this.authLogger = authLogger;
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<?> handleBusinessException(BusinessException ex, HttpServletRequest request) {

		safeLog(ex.getErrorCode(), ex.getMessage());

		return buildResponse(ex.getStatus(), ex.getMessage(), ex.getErrorCode(), request.getRequestURI());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleGeneric(Exception ex, HttpServletRequest request) {

		safeLog("GENERIC-500", ex.getClass().getSimpleName() + " : " + ex.getMessage());

		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected payment error occurred", "GENERIC-500",
				request.getRequestURI());
	}

	private ResponseEntity<?> buildResponse(HttpStatus status, String message, String errorCode, String path) {

		return ResponseEntity.status(status)
				.body(java.util.Map.of("timestamp", LocalDateTime.now(), "status", status.value(), "error",
						status.getReasonPhrase(), "message", message, "errorCode", errorCode, "path", path));
	}

	private void safeLog(String action, String message) {
		try {
			authLogger.log(new LogRequest("PAYMENT", action, "ERROR", null, null, null, message, java.util.Map.of()));
		} catch (Exception ignored) {
		}
	}
}
