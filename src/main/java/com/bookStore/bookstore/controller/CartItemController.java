package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.openapi.api.CartItemsApi;
import com.bookStore.bookstore.openapi.model.CartItemRequest;
import com.bookStore.bookstore.openapi.model.CartItemResponse;
import com.bookStore.bookstore.openapi.model.PageCartItemResponse;
import com.bookStore.bookstore.service.CartItemService;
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
public class CartItemController implements CartItemsApi {

	private final CartItemService cartItemService;

	@Override
	public ResponseEntity<PageCartItemResponse> listCartItems(Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "id,asc");
		return ResponseEntity.ok(pageResponse(cartItemService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<CartItemResponse> createCartItem(CartItemRequest cartItemRequest) {
		CartItemResponse body = cartItemService.create(cartItemRequest);
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<PageCartItemResponse> listCartItemsByUserId(
			UUID userId, Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "id,asc");
		return ResponseEntity.ok(pageResponse(cartItemService.findByUserId(userId, pageable)));
	}

	@Override
	public ResponseEntity<CartItemResponse> getCartItemById(UUID id) {
		return ResponseEntity.ok(cartItemService.findById(id));
	}

	@Override
	public ResponseEntity<CartItemResponse> updateCartItem(UUID id, CartItemRequest cartItemRequest) {
		return ResponseEntity.ok(cartItemService.update(id, cartItemRequest));
	}

	@Override
	public ResponseEntity<Void> deleteCartItem(UUID id) {
		cartItemService.delete(id);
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

	private static PageCartItemResponse pageResponse(Page<CartItemResponse> page) {
		PageCartItemResponse body = new PageCartItemResponse();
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