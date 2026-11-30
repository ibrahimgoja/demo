package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.openapi.model.CartItemRequest;
import com.bookStore.bookstore.openapi.model.CartItemResponse;
import com.bookStore.bookstore.models.entity.BookEntity;
import com.bookStore.bookstore.models.entity.CartItemEntity;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.models.mappers.CartItemMapper;
import com.bookStore.bookstore.repository.BookRepository;
import com.bookStore.bookstore.repository.CartItemRepository;
import com.bookStore.bookstore.repository.UserRepository;
import com.bookStore.bookstore.service.CartItemService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class CartItemServiceImpl implements CartItemService {

	private final CartItemRepository cartItemRepository;
	private final UserRepository userRepository;
	private final BookRepository bookRepository;
	private final CartItemMapper cartItemMapper;

	@Override
	public Page<CartItemResponse> findAll(Pageable pageable) {
		return cartItemRepository.findAll(pageable).map(cartItemMapper::toResponse);
	}

	@Override
	public Page<CartItemResponse> findByUserId(UUID userId, Pageable pageable) {
		if (!userRepository.existsById(userId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + userId);
		}
		return cartItemRepository.findByUser_Id(userId, pageable).map(cartItemMapper::toResponse);
	}

	@Override
	public CartItemResponse findById(UUID id) {
		CartItemEntity item = cartItemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found with id: " + id));
		return cartItemMapper.toResponse(item);
	}

	@Override
	@Transactional
	public CartItemResponse create(@Valid CartItemRequest request) {
		UserEntity user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + request.getUserId()));
		BookEntity book = bookRepository.findById(request.getBookId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + request.getBookId()));
		if (book.getStock() < request.getQuantity()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock for book: " + book.getId());
		}

		return cartItemRepository.findByUser_IdAndBook_Id(request.getUserId(), request.getBookId())
				.map(existing -> {
					existing.setQuantity(existing.getQuantity() + request.getQuantity());
					return cartItemMapper.toResponse(existing);
				})
				.orElseGet(() -> {
					CartItemEntity saved = cartItemRepository.save(CartItemEntity.builder()
							.user(user)
							.book(book)
							.quantity(request.getQuantity())
							.build());
					return cartItemMapper.toResponse(saved);
				});
	}

	@Override
	@Transactional
	public CartItemResponse update(UUID id, @Valid CartItemRequest request) {
		CartItemEntity item = cartItemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found with id: " + id));
		BookEntity book = bookRepository.findById(request.getBookId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + request.getBookId()));
		if (book.getStock() < request.getQuantity()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock for book: " + book.getId());
		}
		item.setQuantity(request.getQuantity());
		item.setBook(book);
		return cartItemMapper.toResponse(item);
	}

	@Override
	@Transactional
	public void delete(UUID id) {
		if (!cartItemRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found with id: " + id);
		}
		cartItemRepository.deleteById(id);
	}
}