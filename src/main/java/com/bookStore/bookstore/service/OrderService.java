package com.bookStore.bookstore.service;

import com.bookStore.bookstore.openapi.model.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {

	Page<OrderResponse> findAll(Pageable pageable);

	Page<OrderResponse> findByUserId(UUID userId, Pageable pageable);

	OrderResponse findById(UUID id);

	OrderResponse checkout(UUID userId);

	void delete(UUID id);
}