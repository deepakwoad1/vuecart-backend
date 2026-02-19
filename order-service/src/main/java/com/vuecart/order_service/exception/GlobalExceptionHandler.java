package com.vuecart.order_service.exception;

import com.vuecart.order_service.dto.LogRequest;
import com.vuecart.order_service.service.AuthLogger;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private final AuthLogger authLogger;

	public GlobalExceptionHandler(AuthLogger authLogger) {
		this.authLogger = authLogger;
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<?> handleBusinessException(BusinessException ex, HttpServletRequest request) {

		safeLog(ex.getErrorCode(), ex.getMessage());

		return ResponseEntity.status(ex.getStatus())
				.body(Map.of("timestamp", LocalDateTime.now(), "status", ex.getStatus().value(), "error",
						ex.getStatus().getReasonPhrase(), "message", ex.getMessage(), "errorCode", ex.getErrorCode(),
						"path", request.getRequestURI()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleGeneric(Exception ex, HttpServletRequest request) {

		safeLog("ORDER-500", ex.getMessage());

		return ResponseEntity.internalServerError()
				.body(Map.of("timestamp", LocalDateTime.now(), "status", 500, "error", "Internal Server Error",
						"message", "Unexpected order error occurred", "errorCode", "ORDER-500", "path",
						request.getRequestURI()));
	}

	private void safeLog(String action, String message) {
		try {
			authLogger.log(new LogRequest("ORDER", action, "ERROR", null, null, null, message, Map.of()));
		} catch (Exception ignored) {
		}
	}
}
