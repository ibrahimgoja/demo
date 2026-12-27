package com.bookStore.bookstore.models.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "audit_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEventEntity {

	@Id
	@Builder.Default
	private UUID id = UUID.randomUUID();

	@Column(name = "event_type", nullable = false, length = 64)
	private String eventType;

	@Column(name = "occurred_at", nullable = false)
	private Instant occurredAt;

	@Column(name = "actor_id")
	private UUID actorId;

	@Column(name = "actor_username", length = 100)
	private String actorUsername;

	@Column(name = "entity_id", nullable = false)
	private UUID entityId;

	@JdbcTypeCode(SqlTypes.JSON)
	private Map<String, Object> payload;
}