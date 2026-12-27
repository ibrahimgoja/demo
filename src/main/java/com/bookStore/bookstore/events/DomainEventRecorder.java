package com.bookStore.bookstore.events;

import com.bookStore.bookstore.config.KafkaEventProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DomainEventRecorder {

	private final ApplicationEventPublisher applicationEventPublisher;
	private final KafkaEventProperties kafkaProperties;

	public void record(DomainEventTypes type, UUID entityId, Map<String, Object> payload) {
		if (!kafkaProperties.enabled()) {
			return;
		}
		UUID actorId = null;
		String actorUsername = null;
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
			actorId = UUID.fromString(jwt.getSubject());
			actorUsername = jwt.getClaimAsString("preferred_username");
			if (actorUsername == null) {
				actorUsername = jwt.getClaimAsString("username");
			}
		}
		Map<String, Object> safePayload = payload == null
				? Map.of()
				: Collections.unmodifiableMap(new LinkedHashMap<>(payload));

		applicationEventPublisher.publishEvent(new DomainEvent(
				UUID.randomUUID(),
				type,
				Instant.now(),
				actorId,
				actorUsername,
				entityId,
				safePayload));
	}
}
