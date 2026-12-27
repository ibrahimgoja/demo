package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.events.DomainEventRecorder;
import com.bookStore.bookstore.events.DomainEventTypes;
import com.bookStore.bookstore.openapi.model.OrderResponse;
import com.bookStore.bookstore.models.entity.CartItemEntity;
import com.bookStore.bookstore.models.entity.OrderEntity;
import com.bookStore.bookstore.models.entity.OrderItemEntity;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.models.mappers.OrderMapper;
import com.bookStore.bookstore.repository.CartItemRepository;
import com.bookStore.bookstore.repository.OrderRepository;
import com.bookStore.bookstore.repository.UserRepository;
import com.bookStore.bookstore.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final CartItemRepository cartItemRepository;
	private final OrderMapper orderMapper;
	private final DomainEventRecorder domainEventRecorder;

	@Override
	public Page<OrderResponse> findAll(Pageable pageable) {
		return orderRepository.findAll(pageable).map(orderMapper::toResponse);
	}

	@Override
	public Page<OrderResponse> findByUserId(UUID userId, Pageable pageable) {
		if (!userRepository.existsById(userId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + userId);
		}
		return orderRepository.findByUser_Id(userId, pageable).map(orderMapper::toResponse);
	}

	@Override
	public OrderResponse findById(UUID id) {
		OrderEntity order = orderRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with id: " + id));
		return orderMapper.toResponse(order);
	}

	@Override
	@Transactional
	public OrderResponse checkout(UUID userId) {
		UserEntity user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + userId));

		List<CartItemEntity> cartItems = cartItemRepository.findByUser_Id(userId);
		if (cartItems.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
		}

		BigDecimal total = BigDecimal.ZERO;
		OrderEntity order = OrderEntity.builder()
				.user(user)
				.orderedAt(LocalDateTime.now())
				.totalPrice(BigDecimal.ZERO)
				.build();

		for (CartItemEntity cartItem : cartItems) {
			if (cartItem.getBook().getStock() < cartItem.getQuantity()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Not enough stock for book: " + cartItem.getBook().getId());
			}
			BigDecimal lineTotal = cartItem.getBook().getPrice()
					.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
			total = total.add(lineTotal);

			OrderItemEntity orderItem = OrderItemEntity.builder()
					.order(order)
					.book(cartItem.getBook())
					.quantity(cartItem.getQuantity())
					.unitPrice(cartItem.getBook().getPrice())
					.build();
			order.getItems().add(orderItem);

			cartItem.getBook().setStock(cartItem.getBook().getStock() - cartItem.getQuantity());
		}

		order.setTotalPrice(total);
		OrderEntity saved = orderRepository.save(order);
		domainEventRecorder.record(DomainEventTypes.ORDER_CREATED, saved.getId(), orderPayload(saved));
		cartItemRepository.deleteAll(cartItems);

		return orderMapper.toResponse(saved);
	}

	@Override
	@Transactional
	public void delete(UUID id) {
		OrderEntity order = orderRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with id: " + id));
		orderRepository.delete(order);
		domainEventRecorder.record(DomainEventTypes.ORDER_DELETED, order.getId(), orderPayload(order));
	}

	private static Map<String, Object> orderPayload(OrderEntity order) {
		return Map.of(
				"userId", order.getUser().getId(),
				"totalPrice", order.getTotalPrice().toPlainString(),
				"items", order.getItems().size());
	}
}