package com.bookStore.bookstore.identity;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bookstore.identity")
public record IdentityProperties(Keycloak keycloak) {

	public record Keycloak(
			String serverUrl,
			String realm,
			String adminClientId,
			String adminClientSecret,
			String resourceClientId,
			String resourceClientSecret) {
	}
}