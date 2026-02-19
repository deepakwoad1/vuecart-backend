package com.vuecart.order_service.dto;

import java.math.BigDecimal;

public record PriceResponse(Long productId, BigDecimal price) {
}
