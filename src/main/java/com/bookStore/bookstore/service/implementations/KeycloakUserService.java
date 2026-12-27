package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.identity.IdentityProperties;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.models.entity.UserRole;
import com.bookStore.bookstore.repository.UserRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakUserService {

	private final Keycloak keycloak;
	private final IdentityProperties identity;
	private final UserRepository userRepository;

	private volatile String resourceClientInternalId;

	public UUID createInKeycloak(String username, String email, String password, UserRole clientRole) {
		UserRole role = clientRole != null ? clientRole : UserRole.CUSTOMER;
		UserRepresentation user = new UserRepresentation();
		user.setUsername(username);
		user.setEmail(email);
		user.setEnabled(true);
		user.setEmailVerified(true);
		try (Response response = realm().users().create(user)) {
			int status = response.getStatus();
			if (status != HttpStatus.CREATED.value()) {
				String errorBody = response.hasEntity() ? response.readEntity(String.class) : "";
				log.warn("Keycloak user create rejected: status={}, username={}, body={}", status, username, errorBody);
				String hint = status == HttpStatus.CONFLICT.value()
						? "User with this username or email already exists in Keycloak"
						: status == HttpStatus.UNAUTHORIZED.value()
								? "Keycloak 26.8.2+: add client scope kc-admin-api (Default) to bookstore-admin, then restart the app"
						: status == HttpStatus.FORBIDDEN.value()
								? "Assign manage-users (or realm-admin) to service-account-bookstore-admin"
								: "See server logs for Keycloak response body";
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"Keycloak user creation failed (HTTP " + status + "). " + hint);
			}
			UUID id = UUID.fromString(CreatedResponseUtil.getCreatedId(response));
			setPassword(id, password);
			grantClientRole(id, role.getCode());
			return id;
		}
	}

	public void updateInKeycloak(UUID id, String username, String email) {
		UserResource user = realm().users().get(id.toString());
		UserRepresentation rep = user.toRepresentation();
		rep.setUsername(username);
		rep.setEmail(email);
		rep.setEnabled(true);
		user.update(rep);
	}

	public void deleteInKeycloak(UUID id) {
		try (Response response = realm().users().delete(id.toString())) {
			if (response.getStatus() == HttpStatus.NOT_FOUND.value()) {
				return;
			}
			if (response.getStatus() >= 400) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak user deletion failed");
			}
		}
	}

	public UserEntity syncFromAdminApi(UUID keycloakUserId) {
		UserRepresentation remote = fetchFromKeycloak(keycloakUserId);
		if (remote == null || !Boolean.TRUE.equals(remote.isEnabled())) {
			userRepository.deleteById(keycloakUserId);
			return null;
		}
		String username = remote.getUsername();
		String email = remote.getEmail();
		if (username == null || username.isBlank() || email == null || email.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak user missing username or email");
		}
		UserRole role = hasClientRole(keycloakUserId, "ADMIN") ? UserRole.ADMIN : UserRole.CUSTOMER;
		UserEntity local = userRepository.findById(keycloakUserId).orElseGet(UserEntity::new);
		local.setId(keycloakUserId);
		local.setUsername(username);
		local.setEmail(email);
		local.setRole(role);
		return userRepository.save(local);
	}

	public void rollbackKeycloakUser(UUID id) {
		try {
			deleteInKeycloak(id);
		} catch (RuntimeException ex) {
			log.warn("Failed to roll back Keycloak user {}: {}", id, ex.getMessage());
		}
	}

	private UserRepresentation fetchFromKeycloak(UUID id) {
		try {
			return realm().users().get(id.toString()).toRepresentation();
		} catch (NotFoundException ex) {
			return null;
		}
	}

	private boolean hasClientRole(UUID userId, String roleName) {
		List<RoleRepresentation> roles = realm().users()
				.get(userId.toString())
				.roles()
				.clientLevel(resourceClientInternalId())
				.listAll();
		return roles.stream().anyMatch(role -> roleName.equals(role.getName()));
	}

	private void setPassword(UUID userId, String password) {
		CredentialRepresentation credential = new CredentialRepresentation();
		credential.setType(CredentialRepresentation.PASSWORD);
		credential.setValue(password);
		credential.setTemporary(false);
		realm().users().get(userId.toString()).resetPassword(credential);
	}

	private void grantClientRole(UUID userId, String roleName) {
		RoleRepresentation role = realm().clients()
				.get(resourceClientInternalId())
				.roles()
				.get(roleName)
				.toRepresentation();
		realm().users()
				.get(userId.toString())
				.roles()
				.clientLevel(resourceClientInternalId())
				.add(List.of(role));
	}

	private String resourceClientInternalId() {
		if (resourceClientInternalId != null) {
			return resourceClientInternalId;
		}
		synchronized (this) {
			if (resourceClientInternalId != null) {
				return resourceClientInternalId;
			}
			String clientId = identity.keycloak().resourceClientId();
			var matches = realm().clients().findByClientId(clientId);
			if (matches.isEmpty()) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak client not found: " + clientId);
			}
			resourceClientInternalId = matches.getFirst().getId();
			return resourceClientInternalId;
		}
	}

	private RealmResource realm() {
		return keycloak.realm(identity.keycloak().realm());
	}
}