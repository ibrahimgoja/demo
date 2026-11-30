package com.bookStore.bookstore.models.dto.auth;

import com.bookStore.bookstore.models.entity.UserRole;

public record AuthSessionResponse(String username, UserRole role) {
}