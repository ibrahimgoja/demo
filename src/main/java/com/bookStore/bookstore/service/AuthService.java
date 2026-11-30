package com.bookStore.bookstore.service;

import com.bookStore.bookstore.models.dto.auth.AuthSessionResponse;
import com.bookStore.bookstore.models.dto.auth.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

	AuthSessionResponse login(LoginRequest request, HttpServletResponse response);

	AuthSessionResponse refresh(HttpServletRequest request, HttpServletResponse response);

	void logout(HttpServletResponse response);
}