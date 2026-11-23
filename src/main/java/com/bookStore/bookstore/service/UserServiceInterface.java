package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.UserRequest;
import com.bookStore.bookstore.models.dto.response.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserServiceInterface {

	Page<UserResponse> findAll(Pageable pageable);

	UserResponse findById(UUID id);

	UserResponse create(@Valid UserRequest request);

	UserResponse update(UUID id, @Valid UserRequest request);

	void delete(UUID id);
}