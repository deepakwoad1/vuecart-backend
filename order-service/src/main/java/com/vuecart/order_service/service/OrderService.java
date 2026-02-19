package com.vuecart.order_service.service;

import com.vuecart.order_service.client.PaymentClient;
import com.vuecart.order_service.client.ProductClient;
import com.vuecart.order_service.dto.LogRequest;
import com.vuecart.order_service.dto.OrderItemRequest;
import com.vuecart.order_service.dto.OrderRequest;
import com.vuecart.order_service.dto.PaymentRequest;
import com.vuecart.order_service.dto.PaymentResponse;
import com.vuecart.order_service.dto.PriceResponse;
import com.vuecart.order_service.entity.Order;
import com.vuecart.order_service.entity.OrderItem;
import com.vuecart.order_service.enums.OrderStatus;
import com.vuecart.order_service.enums.PaymentStatus;
import com.vuecart.order_service.exception.InvalidRequestException;
import com.vuecart.order_service.exception.ProductNotFoundException;
import com.vuecart.order_service.repository.OrderRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final ProductClient productClient;
	private final PaymentClient paymentClient;
	private final AuthLogger authLogger;

	public OrderService(OrderRepository orderRepository, ProductClient productClient, PaymentClient paymentClient,
			AuthLogger authLogger) {
		this.orderRepository = orderRepository;
		this.productClient = productClient;
		this.paymentClient = paymentClient;
		this.authLogger = authLogger;
	}

	public Order createOrder(OrderRequest request, String userId) {

		if (request.getItems() == null || request.getItems().isEmpty()) {
			throw new InvalidRequestException("Order must contain at least one item");
		}

		Order order = new Order();
		order.setUserId(userId);
		order.setStatus(OrderStatus.CREATED);
		order.setPaymentMethod(request.getPaymentMethod());
		order.setCreatedAt(LocalDateTime.now());

		List<Long> productIds = request.getItems().stream().map(OrderItemRequest::getProductId).toList();

		Map<Long, BigDecimal> priceMap = productClient.getProductPrices(productIds).stream()
				.collect(Collectors.toMap(PriceResponse::productId, PriceResponse::price));

		BigDecimal totalAmount = BigDecimal.ZERO;
		List<OrderItem> items = new ArrayList<>();

		for (var itemReq : request.getItems()) {

			BigDecimal price = priceMap.get(itemReq.getProductId());
			if (price == null) {
				throw new ProductNotFoundException(itemReq.getProductId());
			}

			BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(itemReq.getQuantity()));

			OrderItem item = new OrderItem();
			item.setProductId(itemReq.getProductId());
			item.setQuantity(itemReq.getQuantity());
			item.setPrice(price);
			item.setOrder(order);

			items.add(item);
			totalAmount = totalAmount.add(itemTotal);
		}

		order.setItems(items);
		order.setTotalAmount(totalAmount);

		order = orderRepository.save(order);

		try {
			PaymentResponse paymentResponse = paymentClient
					.createPayment(new PaymentRequest(order.getId(), totalAmount, request.getPaymentMethod()));

			if (paymentResponse.status() == PaymentStatus.SUCCESS) {
				order.setStatus(OrderStatus.CONFIRMED);
				safeLogSuccess(order);
			} else {
				order.setStatus(OrderStatus.PAYMENT_FAILED);
				safeLogFailure(order, "Payment returned FAILED status");
			}

		} catch (Exception ex) {
			order.setStatus(OrderStatus.PAYMENT_FAILED);
			safeLogFailure(order, "Payment service error: " + ex.getMessage());
		}

		return orderRepository.save(order);
	}

	public List<Order> getOrdersByUser(String userId) {
		return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
	}

	private void safeLogSuccess(Order order) {
		try {
			authLogger.log(new LogRequest("ORDER", "ORDER_CONFIRMED", "INFO", order.getId().toString(),
					order.getUserId(), null, "Order placed successfully",
					Map.of("totalAmount", order.getTotalAmount(), "status", order.getStatus())));
		} catch (Exception ignored) {
		}
	}

	private void safeLogFailure(Order order, String message) {
		try {
			authLogger.log(new LogRequest("ORDER", "ORDER_FAILED", "ERROR", order.getId().toString(), order.getUserId(),
					null, message, Map.of("status", order.getStatus())));
		} catch (Exception ignored) {
		}
	}
}
