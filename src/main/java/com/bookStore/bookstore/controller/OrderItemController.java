package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.openapi.api.OrderItemsApi;
import com.bookStore.bookstore.openapi.model.OrderItemRequest;
import com.bookStore.bookstore.openapi.model.OrderItemResponse;
import com.bookStore.bookstore.openapi.model.PageOrderItemResponse;
import com.bookStore.bookstore.service.OrderItemService;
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
public class OrderItemController implements OrderItemsApi {

	private final OrderItemService orderItemService;

	@Override
	public ResponseEntity<PageOrderItemResponse> listOrderItems(Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "id,asc");
		return ResponseEntity.ok(pageResponse(orderItemService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<OrderItemResponse> createOrderItem(OrderItemRequest orderItemRequest) {
		OrderItemResponse body = orderItemService.create(orderItemRequest);
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<PageOrderItemResponse> listOrderItemsByOrderId(
			UUID orderId, Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "id,asc");
		return ResponseEntity.ok(pageResponse(orderItemService.findByOrderId(orderId, pageable)));
	}

	@Override
	public ResponseEntity<OrderItemResponse> getOrderItemById(UUID id) {
		return ResponseEntity.ok(orderItemService.findById(id));
	}

	@Override
	public ResponseEntity<OrderItemResponse> updateOrderItem(UUID id, OrderItemRequest orderItemRequest) {
		return ResponseEntity.ok(orderItemService.update(id, orderItemRequest));
	}

	@Override
	public ResponseEntity<Void> deleteOrderItem(UUID id) {
		orderItemService.delete(id);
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

	private static PageOrderItemResponse pageResponse(Page<OrderItemResponse> page) {
		PageOrderItemResponse body = new PageOrderItemResponse();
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