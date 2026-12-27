package com.bookStore.bookstore.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KafkaEventProperties.class)
public class KafkaEventPropertiesConfig {
}