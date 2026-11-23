package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderServiceInterface {

	Page<OrderResponse> findAll(Pageable pageable);

	Page<OrderResponse> findByUserId(UUID userId, Pageable pageable);

	OrderResponse findById(UUID id);

	OrderResponse checkout(UUID userId);

	void delete(UUID id);
}