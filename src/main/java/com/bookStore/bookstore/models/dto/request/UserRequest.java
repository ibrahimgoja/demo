package com.bookStore.bookstore.models.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
		@NotBlank @Email String email,
		@NotBlank @Size(max = 100) String username,
		@Size(min = 4, max = 100) String password
) {
}
