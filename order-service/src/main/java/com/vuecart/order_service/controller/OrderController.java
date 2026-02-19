package com.vuecart.order_service.controller;

import com.vuecart.order_service.dto.OrderRequest;
import com.vuecart.order_service.dto.OrderResponse;
import com.vuecart.order_service.entity.Order;
import com.vuecart.order_service.exception.InvalidRequestException;
import com.vuecart.order_service.service.OrderService;
import com.vuecart.order_service.util.OrderMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	/*
	 * ========================= CREATE ORDER =========================
	 */
	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request,
			@AuthenticationPrincipal Jwt jwt) {

		if (jwt == null) {
			throw new InvalidRequestException("Unauthorized request");
		}

		String userId = jwt.getSubject();

		Order order = orderService.createOrder(request, userId);

		return ResponseEntity.ok(OrderMapper.toOrderResponse(order));
	}

	/*
	 * ========================= GET MY ORDERS =========================
	 */
	@GetMapping("/my")
	public ResponseEntity<List<OrderResponse>> getMyOrders(@AuthenticationPrincipal Jwt jwt) {

		if (jwt == null) {
			throw new InvalidRequestException("Unauthorized request");
		}

		String userId = jwt.getSubject();

		List<OrderResponse> response = orderService.getOrdersByUser(userId).stream().map(OrderMapper::toOrderResponse)
				.toList();

		return ResponseEntity.ok(response);
	}
}
