package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.openapi.api.BooksApi;
import com.bookStore.bookstore.openapi.model.BookRequest;
import com.bookStore.bookstore.openapi.model.BookResponse;
import com.bookStore.bookstore.openapi.model.PageBookResponse;
import com.bookStore.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'SUPER-ADMIN')")
public class BookController implements BooksApi {

	private final BookService bookService;

	@Override
	public ResponseEntity<PageBookResponse> listBooks(String q, Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "title,asc");
		Page<BookResponse> result = bookService.findAll(q, pageable);
		return ResponseEntity.ok(pageResponse(result));
	}

	@Override
	public ResponseEntity<BookResponse> getBookById(UUID id) {
		return ResponseEntity.ok(bookService.findById(id));
	}

	@Override
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPER-ADMIN')")
	public ResponseEntity<BookResponse> createBook(BookRequest bookRequest) {
		BookResponse body = bookService.create(bookRequest);
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPER-ADMIN')")
	public ResponseEntity<BookResponse> updateBook(UUID id, BookRequest bookRequest) {
		return ResponseEntity.ok(bookService.update(id, bookRequest));
	}

	@Override
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPER-ADMIN')")
	public ResponseEntity<Void> deleteBook(UUID id) {
		bookService.delete(id);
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

	private static PageBookResponse pageResponse(Page<BookResponse> page) {
		PageBookResponse body = new PageBookResponse();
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