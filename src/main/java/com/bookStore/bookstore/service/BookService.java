package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.BookRequest;
import com.bookStore.bookstore.models.dto.response.BookResponse;
import com.bookStore.bookstore.models.entity.BookEntity;
import com.bookStore.bookstore.models.mappers.BookMapper;
import com.bookStore.bookstore.repository.BookRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@Validated
@Transactional(readOnly = true)
@AllArgsConstructor
public class BookService implements BookServiceInterface {

	private final BookRepository bookRepository;
	private final BookMapper bookMapper;

	@Override
	public Page<BookResponse> findAll(String keyword, Pageable pageable) {
		return bookRepository
				.findAll(titleContains(keyword), pageable)
				.map(bookMapper::toResponse);
	}

	private static Specification<BookEntity> titleContains(String keyword) {
		return (root, query, cb) -> {
			if (keyword == null || keyword.isBlank()) {
				return cb.conjunction();
			}
			String pattern = "%" + keyword.trim().toLowerCase() + "%";
			return cb.like(cb.lower(root.get("title")), pattern);
		};
	}

	@Override
	public BookResponse findById(UUID id) {
		BookEntity book = bookRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Book not found with id: " + id));
		return bookMapper.toResponse(book);
	}

	@Override
	@Transactional
	public BookResponse create(@Valid BookRequest request) {
		if (bookRepository.existsByIsbn(request.isbn())) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "A book with ISBN " + request.isbn() + " already exists");
		}
		try {
			BookEntity saved = bookRepository.save(bookMapper.toEntity(request));
			return bookMapper.toResponse(saved);
		} catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN may already be in use");
		}
	}

	@Override
	@Transactional
	public BookResponse update(UUID id, @Valid BookRequest request) {
		BookEntity book = bookRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Book not found with id: " + id));
		if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "A book with ISBN " + request.isbn() + " already exists");
		}
		bookMapper.updateFromRequest(request, book);
		return bookMapper.toResponse(book);
	}

	@Override
	@Transactional
	public void delete(UUID id) {
		if (!bookRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + id);
		}
		bookRepository.deleteById(id);
	}
}