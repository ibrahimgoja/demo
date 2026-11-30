package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.openapi.model.OrderItemRequest;
import com.bookStore.bookstore.openapi.model.OrderItemResponse;
import com.bookStore.bookstore.models.entity.BookEntity;
import com.bookStore.bookstore.models.entity.OrderEntity;
import com.bookStore.bookstore.models.entity.OrderItemEntity;
import com.bookStore.bookstore.models.mappers.OrderItemMapper;
import com.bookStore.bookstore.repository.BookRepository;
import com.bookStore.bookstore.repository.OrderItemRepository;
import com.bookStore.bookstore.repository.OrderRepository;
import com.bookStore.bookstore.service.OrderItemService;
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
public class OrderItemServiceImpl implements OrderItemService {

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
		OrderEntity order = orderRepository.findById(request.getOrderId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with id: " + request.getOrderId()));
		BookEntity book = bookRepository.findById(request.getBookId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + request.getBookId()));

		OrderItemEntity saved = orderItemRepository.save(OrderItemEntity.builder()
				.order(order)
				.book(book)
				.quantity(request.getQuantity())
				.unitPrice(request.getUnitPrice())
				.build());
		return orderItemMapper.toResponse(saved);
	}

	@Override
	@Transactional
	public OrderItemResponse update(UUID id, @Valid OrderItemRequest request) {
		OrderItemEntity item = orderItemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found with id: " + id));
		BookEntity book = bookRepository.findById(request.getBookId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + request.getBookId()));

		item.setBook(book);
		item.setQuantity(request.getQuantity());
		item.setUnitPrice(request.getUnitPrice());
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