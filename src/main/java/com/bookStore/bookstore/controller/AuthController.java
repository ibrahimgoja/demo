package com.bookStore.bookstore.controller;

import com.bookStore.bookstore.models.dto.auth.AuthSessionResponse;
import com.bookStore.bookstore.models.dto.auth.LoginRequest;
import com.bookStore.bookstore.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	public AuthSessionResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
		return authService.login(request, response);
	}

	@PostMapping("/refresh")
	public AuthSessionResponse refresh(HttpServletRequest request, HttpServletResponse response) {
		return authService.refresh(request, response);
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void logout(HttpServletResponse response) {
		authService.logout(response);
	}
}