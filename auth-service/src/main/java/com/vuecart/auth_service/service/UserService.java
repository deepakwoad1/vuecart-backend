package com.vuecart.auth_service.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.vuecart.auth_service.entities.AppUser;
import com.vuecart.auth_service.exception.InvalidRequestException;
import com.vuecart.auth_service.exception.ResourceNotFoundException;
import com.vuecart.auth_service.exception.UserAlreadyExistsException;
import com.vuecart.auth_service.repositories.AppUserRepository;

@Service
public class UserService {

	private final AppUserRepository repository;

	public UserService(AppUserRepository repository) {
		this.repository = repository;
	}

	public AppUser createUser(UUID keycloakId, String email, String fullName, String phone) {

		if (email == null || email.isBlank()) {
			throw new InvalidRequestException("Email must not be empty");
		}

		String normalizedEmail = email.toLowerCase().trim();

		if (repository.existsByEmail(normalizedEmail)) {
			throw new UserAlreadyExistsException("User already exists with email: " + normalizedEmail);
		}

		AppUser user = new AppUser();
		user.setKeycloakId(keycloakId);
		user.setEmail(normalizedEmail); // 🔥 save normalized
		user.setFullName(fullName);
		user.setPhoneNumber(phone);

		return repository.save(user);
	}

	public AppUser getCurrentUser(UUID keycloakId) {

		return repository.findByKeycloakId(keycloakId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with keycloakId: " + keycloakId));
	}
}
