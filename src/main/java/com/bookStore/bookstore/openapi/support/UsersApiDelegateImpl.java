package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.service.UserServiceInterface;
import com.bookStore.bookstore.openapi.api.UsersApiDelegate;
import com.bookStore.bookstore.openapi.model.PageUserResponse;
import com.bookStore.bookstore.openapi.model.UserRequest;
import com.bookStore.bookstore.openapi.model.UserResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class UsersApiDelegateImpl implements UsersApiDelegate {

	private final UserServiceInterface userService;
	private final UserOpenApiMapper mapper;

	@Override
	public ResponseEntity<PageUserResponse> listUsers(Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "username,asc");
		return ResponseEntity.ok(mapper.toPageUserResponse(userService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<UserResponse> getUserById(UUID id) {
		return ResponseEntity.ok(mapper.toOpenApiResponse(userService.findById(id)));
	}

	@Override
	public ResponseEntity<UserResponse> createUser(UserRequest userRequest) {
		UserResponse body = mapper.toOpenApiResponse(userService.create(mapper.toInternalRequest(userRequest)));
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<UserResponse> updateUser(UUID id, UserRequest userRequest) {
		return ResponseEntity.ok(mapper.toOpenApiResponse(userService.update(id, mapper.toInternalRequest(userRequest))));
	}

	@Override
	public ResponseEntity<Void> deleteUser(UUID id) {
		userService.delete(id);
		return ResponseEntity.noContent().build();
	}
}