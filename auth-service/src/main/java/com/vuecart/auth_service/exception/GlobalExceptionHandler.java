package com.vuecart.auth_service.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vuecart.auth_service.dto.ErrorResponse;
import com.vuecart.auth_service.dto.LogRequest;
import com.vuecart.auth_service.service.AuthLogger;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private final AuthLogger authLogger;

	public GlobalExceptionHandler(AuthLogger authLogger) {
		this.authLogger = authLogger;
	}

	// ================= BUSINESS EXCEPTION =================

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, HttpServletRequest request) {

		safeLog(ex.getErrorCode(), ex.getClass().getSimpleName() + " : " + ex.getMessage());

		return buildResponse(ex.getStatus(), ex.getMessage(), ex.getErrorCode(), request.getRequestURI());
	}

	// ================= VALIDATION =================

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
			HttpServletRequest request) {

		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(err -> err.getField() + " : " + err.getDefaultMessage()).collect(Collectors.joining(", "));

		safeLog("VALIDATION-400", message);

		return buildResponse(HttpStatus.BAD_REQUEST, message, "VALIDATION-400", request.getRequestURI());
	}

	// ================= GENERIC =================

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {

		safeLog("GENERIC-500", ex.getClass().getSimpleName() + " : " + ex.getMessage());

		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error occurred", "GENERIC-500",
				request.getRequestURI());
	}

	// ================= BUILDER =================

	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, String errorCode,
			String path) {

		ErrorResponse error = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
				errorCode, path);

		return ResponseEntity.status(status).body(error);
	}

	// ================= SAFE LOG =================

	private void safeLog(String action, String message) {
		try {
			authLogger.log(new LogRequest("EXCEPTION", action, "ERROR", null, null, null, message, java.util.Map.of()));
		} catch (Exception ignored) {
		}
	}
}
