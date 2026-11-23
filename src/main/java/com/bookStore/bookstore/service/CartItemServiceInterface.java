package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.CartItemRequest;
import com.bookStore.bookstore.models.dto.response.CartItemResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CartItemServiceInterface {

	Page<CartItemResponse> findAll(Pageable pageable);

	Page<CartItemResponse> findByUserId(UUID userId, Pageable pageable);

	CartItemResponse findById(UUID id);

	CartItemResponse create(@Valid CartItemRequest request);

	CartItemResponse update(UUID id, @Valid CartItemRequest request);

	void delete(UUID id);
}