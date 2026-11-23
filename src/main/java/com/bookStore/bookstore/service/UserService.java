package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.request.UserRequest;
import com.bookStore.bookstore.models.dto.response.UserResponse;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.models.mappers.UserMapper;
import com.bookStore.bookstore.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@Validated
@Transactional(readOnly = true)
@AllArgsConstructor
public class UserService implements UserServiceInterface {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	@Override
	public Page<UserResponse> findAll(Pageable pageable) {
		return userRepository.findAll(pageable).map(userMapper::toResponse);
	}

	@Override
	public UserResponse findById(UUID id) {
		UserEntity user = userRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id));
		return userMapper.toResponse(user);
	}

	@Override
	@Transactional
	public UserResponse create(@Valid UserRequest request) {
		if (request.password() == null || request.password().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
		}
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
		}
		if (userRepository.existsByUsername(request.username())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already in use");
		}
		UserEntity user = userMapper.toEntity(request);
		user.setPassword(passwordEncoder.encode(request.password()));
		UserEntity saved = userRepository.save(user);
		return userMapper.toResponse(saved);
	}

	@Override
	@Transactional
	public UserResponse update(UUID id, @Valid UserRequest request) {
		UserEntity user = userRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id));
		if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
		}
		if (userRepository.existsByUsernameAndIdNot(request.username(), id)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already in use");
		}
		user.setEmail(request.email());
		user.setUsername(request.username());
		if (request.password() != null && !request.password().isBlank()) {
			user.setPassword(passwordEncoder.encode(request.password()));
		}
		return userMapper.toResponse(user);
	}

	@Override
	@Transactional
	public void delete(UUID id) {
		if (!userRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id);
		}
		userRepository.deleteById(id);
	}
}