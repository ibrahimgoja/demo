package com.bookStore.bookstore.service;

import com.bookStore.bookstore.openapi.model.UserRequest;
import com.bookStore.bookstore.openapi.model.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {

	Page<UserResponse> findAll(Pageable pageable);

	UserResponse findById(UUID id);

	UserResponse create(@Valid UserRequest request);

	UserResponse update(UUID id, @Valid UserRequest request);

	void delete(UUID id);
}