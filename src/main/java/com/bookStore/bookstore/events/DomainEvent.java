package com.bookStore.bookstore.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DomainEvent(
		UUID eventId,
		DomainEventTypes type,
		Instant occurredAt,
		UUID actorId,
		String actorUsername,
		UUID entityId,
		Map<String, Object> payload
) {
}
