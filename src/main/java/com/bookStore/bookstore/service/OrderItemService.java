package com.bookStore.bookstore.service;

import com.bookStore.bookstore.openapi.model.OrderItemRequest;
import com.bookStore.bookstore.openapi.model.OrderItemResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderItemService {

	Page<OrderItemResponse> findAll(Pageable pageable);

	Page<OrderItemResponse> findByOrderId(UUID orderId, Pageable pageable);

	OrderItemResponse findById(UUID id);

	OrderItemResponse create(@Valid OrderItemRequest request);

	OrderItemResponse update(UUID id, @Valid OrderItemRequest request);

	void delete(UUID id);
}