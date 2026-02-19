package com.vuecart.auth_service.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vuecart.auth_service.dto.LogRequest;
import com.vuecart.auth_service.dto.RegisterRequest;
import com.vuecart.auth_service.service.AuthLogger;
import com.vuecart.auth_service.service.KeycloakService;
import com.vuecart.auth_service.service.UserService;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final KeycloakService keycloakService;
	private final UserService userService;
	private final AuthLogger authLogger;

	public AuthController( KeycloakService keycloakService,
			UserService userService, AuthLogger authLogger) {

		this.keycloakService = keycloakService;
		this.userService = userService;
		this.authLogger = authLogger;
	}

	@PostMapping("/register")
	@Transactional
	public ResponseEntity<?> registerNew(@Valid @RequestBody RegisterRequest request) {

		UUID keycloakId = null;

		try {

			// Create Keycloak user
			keycloakId = keycloakService.createUser(request.getEmail(), request.getPassword(), request.getFirstName(),
					request.getLastName(), request.getUsername());

			// Create DB user
			userService.createUser(keycloakId, request.getEmail(),
					(request.getFirstName() + " " + request.getLastName()).trim(), request.getPhoneNumber());

			// Success log
			safeLog(new LogRequest("AUTH", "REGISTER_SUCCESS", "INFO", keycloakId.toString(), null, null,
					"User registered successfully",
					Map.of("email", request.getEmail(), "username", request.getUsername())));

			return ResponseEntity.ok(Map.of("message", "User registered successfully"));

		} catch (Exception ex) {

			// Compensation (Rollback Keycloak user)
			if (keycloakId != null) {
				try {
					keycloakService.deleteUser(keycloakId);
				} catch (Exception ignore) {
					// fallback — avoid breaking original exception
				}
			}

			// Failure logging
			safeLog(new LogRequest("AUTH", "REGISTER_FAILED", "ERROR", request.getEmail(), null, null, ex.getMessage(),
					Map.of("email", request.getEmail())));

			throw ex;
		}
	}

	// Safe Logging Wrapper
	private void safeLog(LogRequest request) {
		try {
			authLogger.log(request);
		} catch (Exception ignored) {
			// prevent logger failure from breaking main flow
		}
	}

}
