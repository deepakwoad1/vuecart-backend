package com.vuecart.order_service.client;

import com.vuecart.order_service.dto.PriceResponse;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auth-service", url = "http://localhost:8083")
public interface ProductClient {

	@PostMapping("/api/products/prices")
	List<PriceResponse> getProductPrices(@RequestBody List<Long> productIds);
}
