package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.openapi.api.UsersApi;
import com.bookStore.bookstore.openapi.model.PageUserResponse;
import com.bookStore.bookstore.openapi.model.UserRequest;
import com.bookStore.bookstore.openapi.model.UserResponse;
import com.bookStore.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class UserController implements UsersApi {

	private final UserService userService;

	@Override
	public ResponseEntity<PageUserResponse> listUsers(Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "username,asc");
		Page<UserResponse> result = userService.findAll(pageable);
		return ResponseEntity.ok(pageResponse(result));
	}

	@Override
	public ResponseEntity<UserResponse> getUserById(UUID id) {
		return ResponseEntity.ok(userService.findById(id));
	}

	@Override
	public ResponseEntity<UserResponse> createUser(UserRequest userRequest) {
		UserResponse body = userService.create(userRequest);
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<UserResponse> updateUser(UUID id, UserRequest userRequest) {
		return ResponseEntity.ok(userService.update(id, userRequest));
	}

	@Override
	public ResponseEntity<Void> deleteUser(UUID id) {
		userService.delete(id);
		return ResponseEntity.noContent().build();
	}

	private static Pageable pageable(Integer page, Integer size, String sort, String defaultSort) {
		int pageIndex = page != null ? page : 0;
		int pageSize = size != null ? size : 10;
		String effectiveSort = (sort == null || sort.isBlank()) ? defaultSort : sort;
		String[] parts = effectiveSort.split(",", 2);
		String property = parts[0].trim();
		Sort springSort = parts.length == 1 || parts[1].isBlank()
				? Sort.by(property)
				: Sort.by("desc".equalsIgnoreCase(parts[1].trim()) ? Sort.Direction.DESC : Sort.Direction.ASC, property);
		return PageRequest.of(pageIndex, pageSize, springSort);
	}

	private static PageUserResponse pageResponse(Page<UserResponse> page) {
		PageUserResponse body = new PageUserResponse();
		body.setContent(page.getContent());
		body.setTotalElements(page.getTotalElements());
		body.setTotalPages(page.getTotalPages());
		body.setSize(page.getSize());
		body.setNumber(page.getNumber());
		body.setFirst(page.isFirst());
		body.setLast(page.isLast());
		body.setEmpty(page.isEmpty());
		body.setNumberOfElements(page.getNumberOfElements());
		return body;
	}
}