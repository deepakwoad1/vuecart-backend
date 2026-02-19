package com.vuecart.log_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vuecart.log_service.dto.LogRequest;
import com.vuecart.log_service.service.LogService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/logs")
public class LogController {

	private static final Logger log = LoggerFactory.getLogger(LogController.class);

	private final LogService service;

	public LogController(LogService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<Void> createLog(@RequestBody @Valid LogRequest request) {

		log.debug("Received log request for service: {}", request.serviceName());

		service.save(request);

		return ResponseEntity.accepted().build();
	}
}
