package com.bookStore.bookstore.openapi.support;

import com.bookStore.bookstore.service.OrderItemServiceInterface;
import com.bookStore.bookstore.openapi.api.OrderItemsApiDelegate;
import com.bookStore.bookstore.openapi.model.OrderItemRequest;
import com.bookStore.bookstore.openapi.model.OrderItemResponse;
import com.bookStore.bookstore.openapi.model.PageOrderItemResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class OrderItemsApiDelegateImpl implements OrderItemsApiDelegate {

	private final OrderItemServiceInterface orderItemService;
	private final OrderItemOpenApiMapper mapper;

	@Override
	public ResponseEntity<PageOrderItemResponse> listOrderItems(Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "quantity,desc");
		return ResponseEntity.ok(mapper.toPageOrderItemResponse(orderItemService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<PageOrderItemResponse> listOrderItemsByOrderId(
			UUID orderId, Integer page, Integer size, String sort) {
		Pageable pageable = OpenApiPageableSupport.toPageable(page, size, sort, "quantity,desc");
		return ResponseEntity.ok(mapper.toPageOrderItemResponse(orderItemService.findByOrderId(orderId, pageable)));
	}

	@Override
	public ResponseEntity<OrderItemResponse> getOrderItemById(UUID id) {
		return ResponseEntity.ok(mapper.toOpenApiResponse(orderItemService.findById(id)));
	}

	@Override
	public ResponseEntity<OrderItemResponse> createOrderItem(OrderItemRequest orderItemRequest) {
		OrderItemResponse body = mapper.toOpenApiResponse(
				orderItemService.create(mapper.toInternalRequest(orderItemRequest)));
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<OrderItemResponse> updateOrderItem(UUID id, OrderItemRequest orderItemRequest) {
		return ResponseEntity.ok(
				mapper.toOpenApiResponse(orderItemService.update(id, mapper.toInternalRequest(orderItemRequest))));
	}

	@Override
	public ResponseEntity<Void> deleteOrderItem(UUID id) {
		orderItemService.delete(id);
		return ResponseEntity.noContent().build();
	}
}