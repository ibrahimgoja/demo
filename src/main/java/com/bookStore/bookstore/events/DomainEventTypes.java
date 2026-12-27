package com.bookStore.bookstore.events;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DomainEventTypes {
	BOOK_CREATED("book.created"),
	BOOK_DELETED("book.deleted"),
	USER_CREATED("user.created"),
	USER_DELETED("user.deleted"),
	ORDER_CREATED("order.created"),
	ORDER_DELETED("order.deleted");

	@JsonValue
	private final String value;
}
