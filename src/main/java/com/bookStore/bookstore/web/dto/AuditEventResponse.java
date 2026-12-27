package com.bookStore.bookstore.web.dto;

import com.bookStore.bookstore.models.entity.AuditEventEntity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuditEventResponse(
		UUID id,
		String eventType,
		Instant occurredAt,
		UUID actorId,
		String actorUsername,
		UUID entityId,
		Map<String, Object> payload
) {

	public static AuditEventResponse from(AuditEventEntity entity) {
		return new AuditEventResponse(
				entity.getId(),
				entity.getEventType(),
				entity.getOccurredAt(),
				entity.getActorId(),
				entity.getActorUsername(),
				entity.getEntityId(),
				entity.getPayload());
	}
}
