package com.vuecart.auth_service.service;

import java.util.UUID;

import javax.ws.rs.core.Response;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.vuecart.auth_service.exception.KeycloakUserCreationException;

@Service
public class KeycloakService {

	private final Keycloak keycloak;

	@Value("${keycloak.realm}")
	private String realm;

	public KeycloakService(Keycloak keycloak) {
		this.keycloak = keycloak;
	}

	public UUID createUser(String email, String password, String firstName, String lastName, String username) {

		Response response = null;

		try {

			UserRepresentation user = new UserRepresentation();
			user.setUsername(username);
			user.setEmail(email);
			user.setFirstName(firstName);
			user.setLastName(lastName);
			user.setEnabled(true);
			user.setEmailVerified(false);

			response = keycloak.realm(realm).users().create(user);

			if (response.getStatus() != Response.Status.CREATED.getStatusCode()) {

				String error = response.readEntity(String.class);

				throw new KeycloakUserCreationException("Failed to create user in Keycloak: " + error, null);
			}

			String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");

			setPassword(userId, password);

			return UUID.fromString(userId);

		} catch (Exception ex) {

			throw new KeycloakUserCreationException("Keycloak user creation failed", ex);

		} finally {
			if (response != null) {
				response.close();
			}
		}
	}

	private void setPassword(String userId, String password) {

		CredentialRepresentation credential = new CredentialRepresentation();
		credential.setType(CredentialRepresentation.PASSWORD);
		credential.setValue(password);
		credential.setTemporary(false);

		try {
			keycloak.realm(realm).users().get(userId).resetPassword(credential);
		} catch (Exception ex) {
			throw new KeycloakUserCreationException("Password setup failed in Keycloak", ex);
		}
	}

	public void deleteUser(UUID userId) {

		try {
			Response response = keycloak.realm(realm).users().delete(userId.toString());

			if (response.getStatus() != Response.Status.NO_CONTENT.getStatusCode()) {
				throw new KeycloakUserCreationException("Failed to delete user from Keycloak", null);
			}

		} catch (Exception ex) {
			throw new KeycloakUserCreationException("Keycloak user deletion failed", ex);
		}
	}
}
