package com.bookStore.bookstore.repository;

import com.bookStore.bookstore.models.entity.OrderItemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, UUID> {

	List<OrderItemEntity> findByOrder_Id(UUID orderId);

	Page<OrderItemEntity> findByOrder_Id(UUID orderId, Pageable pageable);
}
