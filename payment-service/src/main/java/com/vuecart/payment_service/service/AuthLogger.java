package com.vuecart.payment_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.vuecart.payment_service.dto.LogRequest;

@Service
public class AuthLogger {
	private final RestTemplate restTemplate;
	private final String logServiceUrl;

	public AuthLogger(RestTemplate restTemplate, @Value("${log.service.url}") String logServiceUrl) {
		this.restTemplate = restTemplate;
		this.logServiceUrl = logServiceUrl;
	}

	@Async
	public void log(LogRequest request) {
		try {
			System.out.println("Inside logs");
			restTemplate.postForEntity(logServiceUrl + "/logs", request, Void.class);
		} catch (Exception ex) {
			System.out.println(ex);
			// intentionally ignored
			// logging must NEVER break auth flow
		}
	}
}
