package com.vuecart.auth_service.dto;

import java.math.BigDecimal;

public record PriceResponse(Long productId, BigDecimal price) {
}
