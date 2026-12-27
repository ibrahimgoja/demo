package com.bookStore.bookstore.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableKafka
@ConditionalOnProperty(name = "bookstore.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class KafkaConfig {

	public static final String DEAD_LETTER_SUFFIX = "-dlt";

	@Bean
	NewTopic domainEventsTopic(KafkaEventProperties properties) {
		return TopicBuilder.name(properties.topic()).partitions(1).replicas(1).build();
	}

	@Bean
	NewTopic domainEventsDeadLetterTopic(KafkaEventProperties properties) {
		return TopicBuilder.name(properties.topic() + DEAD_LETTER_SUFFIX).partitions(1).replicas(1).build();
	}

	@Bean
	DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
		DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
		return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));
	}
}
