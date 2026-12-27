package com.bookStore.bookstore.events;

import com.bookStore.bookstore.models.entity.AuditEventEntity;
import com.bookStore.bookstore.repository.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "bookstore.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class DomainEventAuditConsumer {

	private final AuditEventRepository auditEventRepository;

	@KafkaListener(topics = "${bookstore.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
	public void consume(DomainEvent event) {
		UUID eventId = event.eventId() != null ? event.eventId() : UUID.randomUUID();

		if (auditEventRepository.existsById(eventId)) {
			log.debug("Skipping duplicate event {}", eventId);
			return;
		}

		auditEventRepository.save(AuditEventEntity.builder()
				.id(eventId)
				.eventType(event.type().getValue())
				.occurredAt(event.occurredAt())
				.actorId(event.actorId())
				.actorUsername(event.actorUsername())
				.entityId(event.entityId())
				.payload(event.payload())
				.build());
	}
}
