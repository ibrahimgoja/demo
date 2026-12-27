package com.bookStore.bookstore.repository;

import com.bookStore.bookstore.models.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

	Optional<UserEntity> findByUsername(String username);

	Optional<UserEntity> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByUsername(String username);

	boolean existsByEmailAndIdNot(String email, UUID id);

	boolean existsByUsernameAndIdNot(String username, UUID id);
}
