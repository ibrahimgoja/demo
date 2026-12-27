package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.events.DomainEventRecorder;
import com.bookStore.bookstore.events.DomainEventTypes;
import com.bookStore.bookstore.identity.IdentityProperties;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.models.entity.UserRole;
import com.bookStore.bookstore.models.mappers.UserMapper;
import com.bookStore.bookstore.openapi.model.LoginRequest;
import com.bookStore.bookstore.openapi.model.LoginResponse;
import com.bookStore.bookstore.openapi.model.UserRequest;
import com.bookStore.bookstore.openapi.model.UserResponse;
import com.bookStore.bookstore.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.bookStore.bookstore.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final KeycloakUserService keycloakUserService;
	private final IdentityProperties identity;
	private final RestClient.Builder restClientBuilder;
	private final DomainEventRecorder domainEventRecorder;

	@Override
	public Page<UserResponse> findAll(Pageable pageable) {
		return userRepository.findAll(pageable).map(userMapper::toResponse);
	}

	@Override
	public UserResponse findById(UUID id) {
		UserEntity user = userRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id));
		return userMapper.toResponse(user);
	}

	@Override
	public LoginResponse login(@Valid LoginRequest request) {
		IdentityProperties.Keycloak kc = identity.keycloak();
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", "password");
		form.add("client_id", kc.resourceClientId());
		form.add("username", request.getUsername());
		form.add("password", request.getPassword());
		if (StringUtils.hasText(kc.resourceClientSecret())) {
			form.add("client_secret", kc.resourceClientSecret());
		}
		String tokenUri = kc.serverUrl() + "/realms/" + kc.realm() + "/protocol/openid-connect/token";
		try {
			return restClientBuilder.build().post()
					.uri(tokenUri)
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.body(form)
					.retrieve()
					.body(LoginResponse.class);
		} catch (RestClientResponseException ex) {
			if (ex.getStatusCode().value() == HttpStatus.UNAUTHORIZED.value()
					|| ex.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
			}
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak login failed");
		}
	}

	@Override
	public UserResponse getCurrentUser(Jwt jwt) {
		UUID id = UUID.fromString(jwt.getSubject());
		return userRepository.findById(id)
				.map(userMapper::toResponse)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"No local profile for Keycloak user " + id + ". Create the user via POST /api/users."));
	}

	@Override
	@Transactional(readOnly = false)
	public UserResponse create(@Valid UserRequest request) {
		if (request.getPassword() == null || request.getPassword().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
		}
		assertUniqueEmailAndUsername(request.getEmail(), request.getUsername(), null);
		UserRole createRole = callerIsSuperAdmin()
				? toEntityRole(request.getRole())
				: UserRole.CUSTOMER;
		UUID id = keycloakUserService.createInKeycloak(
				request.getUsername(), request.getEmail(), request.getPassword(), createRole);
		try {
			UserEntity saved = keycloakUserService.syncFromAdminApi(id);
			if (saved == null) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "User missing after Keycloak create");
			}
			domainEventRecorder.record(DomainEventTypes.USER_CREATED, saved.getId(), userPayload(saved));
			return userMapper.toResponse(saved);
		} catch (RuntimeException ex) {
			keycloakUserService.rollbackKeycloakUser(id);
			throw ex;
		}
	}

	@Override
	@Transactional(readOnly = false)
	public UserResponse update(UUID id, @Valid UserRequest request) {
		if (!userRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id);
		}
		assertUniqueEmailAndUsername(request.getEmail(), request.getUsername(), id);
		keycloakUserService.updateInKeycloak(id, request.getUsername(), request.getEmail());
		UserEntity saved = keycloakUserService.syncFromAdminApi(id);
		if (saved == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id);
		}
		return userMapper.toResponse(saved);
	}

	@Override
	@Transactional(readOnly = false)
	public void delete(UUID id) {
		UserEntity user = userRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id));
		keycloakUserService.deleteInKeycloak(id);
		userRepository.delete(user);
		domainEventRecorder.record(DomainEventTypes.USER_DELETED, user.getId(), userPayload(user));
	}

	private static Map<String, Object> userPayload(UserEntity user) {
		return Map.of(
				"username", user.getUsername(),
				"email", user.getEmail(),
				"role", user.getRole().name());
	}

	private static boolean callerIsSuperAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream()
				.anyMatch(granted -> "ROLE_SUPER-ADMIN".equals(granted.getAuthority()));
	}

	private static UserRole toEntityRole(com.bookStore.bookstore.openapi.model.UserRole apiRole) {
		if (apiRole == null) {
			return UserRole.CUSTOMER;
		}
		return UserRole.valueOf(apiRole.name());
	}

	private void assertUniqueEmailAndUsername(String email, String username, UUID exceptId) {
		if (exceptId == null) {
			if (userRepository.existsByEmail(email)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
			}
			if (userRepository.existsByUsername(username)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already in use");
			}
			return;
		}
		if (userRepository.existsByEmailAndIdNot(email, exceptId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
		}
		if (userRepository.existsByUsernameAndIdNot(username, exceptId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already in use");
		}
	}
}