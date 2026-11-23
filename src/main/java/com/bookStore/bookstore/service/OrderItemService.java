package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.OrderItemRequest;
import com.bookStore.bookstore.models.dto.response.OrderItemResponse;
import com.bookStore.bookstore.models.entity.BookEntity;
import com.bookStore.bookstore.models.entity.OrderEntity;
import com.bookStore.bookstore.models.entity.OrderItemEntity;
import com.bookStore.bookstore.models.mappers.OrderItemMapper;
import com.bookStore.bookstore.repository.BookRepository;
import com.bookStore.bookstore.repository.OrderItemRepository;
import com.bookStore.bookstore.repository.OrderRepository;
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
public class OrderItemService implements OrderItemServiceInterface {

	private final OrderItemRepository orderItemRepository;
	private final OrderRepository orderRepository;
	private final BookRepository bookRepository;
	private final OrderItemMapper orderItemMapper;

	@Override
	public Page<OrderItemResponse> findAll(Pageable pageable) {
		return orderItemRepository.findAll(pageable).map(orderItemMapper::toResponse);
	}

	@Override
	public Page<OrderItemResponse> findByOrderId(UUID orderId, Pageable pageable) {
		if (!orderRepository.existsById(orderId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with id: " + orderId);
		}
		return orderItemRepository.findByOrder_Id(orderId, pageable).map(orderItemMapper::toResponse);
	}

	@Override
	public OrderItemResponse findById(UUID id) {
		OrderItemEntity item = orderItemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found with id: " + id));
		return orderItemMapper.toResponse(item);
	}

	@Override
	@Transactional
	public OrderItemResponse create(@Valid OrderItemRequest request) {
		OrderEntity order = orderRepository.findById(request.orderId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with id: " + request.orderId()));
		BookEntity book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + request.bookId()));

		OrderItemEntity saved = orderItemRepository.save(OrderItemEntity.builder()
				.order(order)
				.book(book)
				.quantity(request.quantity())
				.unitPrice(request.unitPrice())
				.build());
		return orderItemMapper.toResponse(saved);
	}

	@Override
	@Transactional
	public OrderItemResponse update(UUID id, @Valid OrderItemRequest request) {
		OrderItemEntity item = orderItemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found with id: " + id));
		BookEntity book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + request.bookId()));

		item.setBook(book);
		item.setQuantity(request.quantity());
		item.setUnitPrice(request.unitPrice());
		return orderItemMapper.toResponse(item);
	}

	@Override
	@Transactional
	public void delete(UUID id) {
		if (!orderItemRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found with id: " + id);
		}
		orderItemRepository.deleteById(id);
	}
}