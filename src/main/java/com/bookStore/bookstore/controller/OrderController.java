package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.openapi.api.OrdersApi;
import com.bookStore.bookstore.openapi.model.OrderResponse;
import com.bookStore.bookstore.openapi.model.PageOrderResponse;
import com.bookStore.bookstore.service.OrderService;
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
public class OrderController implements OrdersApi {

	private final OrderService orderService;

	@Override
	public ResponseEntity<PageOrderResponse> listOrders(Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "orderedAt,desc");
		return ResponseEntity.ok(pageResponse(orderService.findAll(pageable)));
	}

	@Override
	public ResponseEntity<PageOrderResponse> listOrdersByUserId(UUID userId, Integer page, Integer size, String sort) {
		Pageable pageable = pageable(page, size, sort, "orderedAt,desc");
		return ResponseEntity.ok(pageResponse(orderService.findByUserId(userId, pageable)));
	}

	@Override
	public ResponseEntity<OrderResponse> checkoutOrder(UUID userId) {
		OrderResponse body = orderService.checkout(userId);
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@Override
	public ResponseEntity<OrderResponse> getOrderById(UUID id) {
		return ResponseEntity.ok(orderService.findById(id));
	}

	@Override
	public ResponseEntity<Void> deleteOrder(UUID id) {
		orderService.delete(id);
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

	private static PageOrderResponse pageResponse(Page<OrderResponse> page) {
		PageOrderResponse body = new PageOrderResponse();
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