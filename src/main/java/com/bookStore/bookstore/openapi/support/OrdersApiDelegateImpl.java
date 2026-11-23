package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.service.OrderServiceInterface;
import com.bookStore.bookstore.openapi.api.OrdersApiDelegate;
import com.bookStore.bookstore.openapi.model.OrderResponse;
import com.bookStore.bookstore.openapi.model.PageOrderResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class OrdersApiDelegateImpl implements OrdersApiDelegate {

	private final OrderServiceInterface orderService;
	private final OrderOpenApiMapper mapper;

	@Override
	public ResponseEntity<PageOrderResponse> listOrders(Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "orderedAt,desc");
		return ResponseEntity.ok(mapper.toPageOrderResponse(orderService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<PageOrderResponse> listOrdersByUserId(UUID userId, Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "orderedAt,desc");
		return ResponseEntity.ok(mapper.toPageOrderResponse(orderService.findByUserId(userId, pageable)));
	}

	@Override
	public ResponseEntity<OrderResponse> getOrderById(UUID id) {
		return ResponseEntity.ok(mapper.toOpenApiResponse(orderService.findById(id)));
	}

	@Override
	public ResponseEntity<OrderResponse> checkoutOrder(UUID userId) {
		OrderResponse body = mapper.toOpenApiResponse(orderService.checkout(userId));
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<Void> deleteOrder(UUID id) {
		orderService.delete(id);
		return ResponseEntity.noContent().build();
	}
}