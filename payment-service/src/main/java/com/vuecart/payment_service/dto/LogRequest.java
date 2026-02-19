package com.vuecart.payment_service.dto;

public record LogRequest(String serviceName, String eventType, String level, String userId, String requestId,
		String correlationId, String message, Object payload) {
}
