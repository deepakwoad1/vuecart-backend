package com.vuecart.auth_service.service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.vuecart.auth_service.dto.PriceResponse;
import com.vuecart.auth_service.dto.ProductResponse;
import com.vuecart.auth_service.entities.Product;
import com.vuecart.auth_service.exception.InvalidRequestException;
import com.vuecart.auth_service.exception.ResourceNotFoundException;
import com.vuecart.auth_service.repositories.ProductRepository;
import com.vuecart.auth_service.util.ProductMapper;

@Service
public class ProductService {

	private final ProductRepository repository;

	public ProductService(ProductRepository repository) {
		this.repository = repository;
	}

	// ================= GET SINGLE PRODUCT =================

	@Cacheable(value = "products", key = "#id")
	public ProductResponse getProduct(Long id) {

		validateId(id);

		Product product = repository.findByIdAndStatus(id, "ACTIVE")
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id=" + id));

		return ProductMapper.toResponse(product);
	}

	// ================= GET ALL PRODUCTS =================

	@Cacheable(value = "products-all")
	public List<ProductResponse> getAllProducts() {

		return repository.findAll().stream().filter(p -> "ACTIVE".equals(p.getStatus())).map(ProductMapper::toResponse)
				.collect(Collectors.toList());
	}

	// ================= GET PRICES =================

	@Cacheable(value = "product-prices", key = "#productIds")
	public List<PriceResponse> getPrices(List<Long> productIds) {

		validateProductIds(productIds);

//		List<Long> sortedIds = productIds.stream().sorted().toList();

		List<Product> products = repository.findAllById(productIds);

		if (products.size() != productIds.size()) {
			throw new ResourceNotFoundException("Some products not found");
		}

		return products.stream().map(p -> new PriceResponse(p.getId(), p.getPrice())).toList();
	}

	// ================= VALIDATIONS =================

	private void validateId(Long id) {

		if (id == null || id <= 0) {
			throw new InvalidRequestException("Invalid product id");
		}
	}

	private void validateProductIds(List<Long> productIds) {

		if (productIds == null || productIds.isEmpty()) {
			throw new InvalidRequestException("Product ID list cannot be empty");
		}

		if (productIds.stream().anyMatch(Objects::isNull)) {
			throw new InvalidRequestException("Product IDs cannot contain null values");
		}
	}
}
