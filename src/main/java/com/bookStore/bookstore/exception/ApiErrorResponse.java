package com.bookStore.bookstore.exception;

import java.util.Map;

/** JSON body returned when something goes wrong. */
public record ApiErrorResponse(
		int status,
		String message,
		String path,
		Map<String, String> errors
) {
}