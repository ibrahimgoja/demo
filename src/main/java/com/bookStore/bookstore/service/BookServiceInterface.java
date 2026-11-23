package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.BookRequest;
import com.bookStore.bookstore.models.dto.response.BookResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BookServiceInterface {

	Page<BookResponse> findAll(String keyword, Pageable pageable);

	BookResponse findById(UUID id);

	BookResponse create(@Valid BookRequest request);

	BookResponse update(UUID id, @Valid BookRequest request);

	void delete(UUID id);
}