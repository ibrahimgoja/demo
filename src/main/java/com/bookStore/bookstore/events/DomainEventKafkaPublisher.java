package com.bookStore.bookstore.events;

import com.bookStore.bookstore.config.KafkaEventProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "bookstore.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class DomainEventKafkaPublisher {

	private final KafkaTemplate<String, DomainEvent> kafkaTemplate;
	private final KafkaEventProperties kafkaProperties;

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void afterCommit(DomainEvent event) {
		try {
			kafkaTemplate.send(kafkaProperties.topic(), event.entityId().toString(), event)
					.whenComplete((result, ex) -> {
						if (ex != null) {
							log.error("Kafka publish failed for {} {} (event {})",
									event.type(), event.entityId(), event.eventId(), ex);
						} else {
							log.debug("Published {} to {}-{}@{}", event.type(),
									result.getRecordMetadata().topic(),
									result.getRecordMetadata().partition(),
									result.getRecordMetadata().offset());
						}
					});
		} catch (RuntimeException ex) {
			log.error("Could not send {} {} to Kafka", event.type(), event.entityId(), ex);
		}
	}
}
