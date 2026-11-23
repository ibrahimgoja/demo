package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.service.BookServiceInterface;
import com.bookStore.bookstore.openapi.api.BooksApiDelegate;
import com.bookStore.bookstore.openapi.model.BookRequest;
import com.bookStore.bookstore.openapi.model.BookResponse;
import com.bookStore.bookstore.openapi.model.PageBookResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class BooksApiDelegateImpl implements BooksApiDelegate {

	private final BookServiceInterface bookService;
	private final BookOpenApiMapper mapper;

	@Override
	public ResponseEntity<PageBookResponse> listBooks(String q, Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "title,asc");
		PageBookResponse body = mapper.toPageBookResponse(bookService.findAll(q, pageable));
		return ResponseEntity.ok(body);
	}

	@Override
	public ResponseEntity<BookResponse> getBookById(UUID id) {
		return ResponseEntity.ok(mapper.toOpenApiResponse(bookService.findById(id)));
	}

	@Override
	public ResponseEntity<BookResponse> createBook(BookRequest bookRequest) {
		BookResponse body = mapper.toOpenApiResponse(
				bookService.create(mapper.toInternalRequest(bookRequest)));
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<BookResponse> updateBook(UUID id, BookRequest bookRequest) {
		BookResponse body = mapper.toOpenApiResponse(
				bookService.update(id, mapper.toInternalRequest(bookRequest)));
		return ResponseEntity.ok(body);
	}

	@Override
	public ResponseEntity<Void> deleteBook(UUID id) {
		bookService.delete(id);
		return ResponseEntity.noContent().build();
	}

}
