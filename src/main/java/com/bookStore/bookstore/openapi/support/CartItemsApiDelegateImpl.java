package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.service.CartItemServiceInterface;
import com.bookStore.bookstore.openapi.api.CartItemsApiDelegate;
import com.bookStore.bookstore.openapi.model.CartItemRequest;
import com.bookStore.bookstore.openapi.model.CartItemResponse;
import com.bookStore.bookstore.openapi.model.PageCartItemResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CartItemsApiDelegateImpl implements CartItemsApiDelegate {

	private final CartItemServiceInterface cartItemService;
	private final CartItemOpenApiMapper mapper;

	@Override
	public ResponseEntity<PageCartItemResponse> listCartItems(Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "quantity,desc");
		return ResponseEntity.ok(mapper.toPageCartItemResponse(cartItemService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<PageCartItemResponse> listCartItemsByUserId(UUID userId, Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "quantity,desc");
		return ResponseEntity.ok(mapper.toPageCartItemResponse(cartItemService.findByUserId(userId, pageable)));
	}

	@Override
	public ResponseEntity<CartItemResponse> getCartItemById(UUID id) {
		return ResponseEntity.ok(mapper.toOpenApiResponse(cartItemService.findById(id)));
	}

	@Override
	public ResponseEntity<CartItemResponse> createCartItem(CartItemRequest cartItemRequest) {
		CartItemResponse body = mapper.toOpenApiResponse(
				cartItemService.create(mapper.toInternalRequest(cartItemRequest)));
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<CartItemResponse> updateCartItem(UUID id, CartItemRequest cartItemRequest) {
		return ResponseEntity.ok(
				mapper.toOpenApiResponse(cartItemService.update(id, mapper.toInternalRequest(cartItemRequest))));
	}

	@Override
	public ResponseEntity<Void> deleteCartItem(UUID id) {
		cartItemService.delete(id);
		return ResponseEntity.noContent().build();
	}
}