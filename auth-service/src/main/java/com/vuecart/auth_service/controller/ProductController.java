package com.vuecart.auth_service.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vuecart.auth_service.dto.LogRequest;
import com.vuecart.auth_service.dto.PriceResponse;
import com.vuecart.auth_service.dto.ProductResponse;
import com.vuecart.auth_service.service.AuthLogger;
import com.vuecart.auth_service.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService service;
	private final AuthLogger authLogger;

	public ProductController(ProductService service, AuthLogger authLogger) {
		this.service = service;
		this.authLogger = authLogger;
		
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {

		ProductResponse response = service.getProduct(id);

		safeLog(new LogRequest("PRODUCT", "FETCH_PRODUCT", "INFO", String.valueOf(id), null, null,
				"Product fetched successfully", Map.of("productId", id)));

		return ResponseEntity.ok(response);
	}

	@GetMapping
	public ResponseEntity<List<ProductResponse>> getAllProducts() {

		List<ProductResponse> products = service.getAllProducts();

		safeLog(new LogRequest("PRODUCT", "FETCH_ALL_PRODUCTS", "INFO", null, null, null, "Fetched all products",
				Map.of("count", products.size())));

		return ResponseEntity.ok(products);
	}

	@PostMapping("/prices")
	public ResponseEntity<List<PriceResponse>> getProductPrices(@RequestBody List<Long> productIds) {

		List<PriceResponse> prices = service.getPrices(productIds);

		safeLog(new LogRequest("PRODUCT", "FETCH_PRODUCT_PRICES", "INFO", null, null, null, "Fetched product prices",
				Map.of("productIds", productIds == null ? List.of() : productIds)));

		return ResponseEntity.ok(prices);
	}

	private void safeLog(LogRequest request) {
		try {
			authLogger.log(request);
		} catch (Exception ignored) {
		}
	}
}
