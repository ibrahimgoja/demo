package com.bookStore.bookstore.repository;

import com.bookStore.bookstore.models.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

	List<OrderEntity> findByUser_Id(UUID userId);

	Page<OrderEntity> findByUser_Id(UUID userId, Pageable pageable);
}
