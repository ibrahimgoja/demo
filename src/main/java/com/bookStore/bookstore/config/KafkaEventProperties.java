package com.bookStore.bookstore.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bookstore.kafka")
public record KafkaEventProperties(boolean enabled, String topic) {
}