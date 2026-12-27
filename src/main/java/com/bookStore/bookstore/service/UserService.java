package com.bookStore.bookstore.service;

import com.bookStore.bookstore.openapi.model.LoginRequest;
import com.bookStore.bookstore.openapi.model.LoginResponse;
import com.bookStore.bookstore.openapi.model.UserRequest;
import com.bookStore.bookstore.openapi.model.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public interface UserService {

	Page<UserResponse> findAll(Pageable pageable);

	UserResponse findById(UUID id);

	UserResponse getCurrentUser(Jwt jwt);

	LoginResponse login(@Valid LoginRequest request);

	UserResponse create(@Valid UserRequest request);

	UserResponse update(UUID id, @Valid UserRequest request);

	void delete(UUID id);
}