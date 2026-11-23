package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.OrderItemRequest;
import com.bookStore.bookstore.models.dto.response.OrderItemResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderItemServiceInterface {

	Page<OrderItemResponse> findAll(Pageable pageable);

	Page<OrderItemResponse> findByOrderId(UUID orderId, Pageable pageable);

	OrderItemResponse findById(UUID id);

	OrderItemResponse create(@Valid OrderItemRequest request);

	OrderItemResponse update(UUID id, @Valid OrderItemRequest request);

	void delete(UUID id);
}