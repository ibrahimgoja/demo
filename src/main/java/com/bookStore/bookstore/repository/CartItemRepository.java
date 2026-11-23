package com.bookStore.bookstore.repository;

import com.bookStore.bookstore.models.entity.CartItemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItemEntity, UUID> {

	List<CartItemEntity> findByUser_Id(UUID userId);

	Page<CartItemEntity> findByUser_Id(UUID userId, Pageable pageable);

	Optional<CartItemEntity> findByUser_IdAndBook_Id(UUID userId, UUID bookId);
}
