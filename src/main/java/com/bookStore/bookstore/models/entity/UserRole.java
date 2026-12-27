package com.bookStore.bookstore.models.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
	ADMIN("ADMIN"),
	CUSTOMER("CUSTOMER");

	private final String code;
}