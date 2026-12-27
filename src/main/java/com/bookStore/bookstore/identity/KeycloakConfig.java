package com.bookStore.bookstore.identity;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(IdentityProperties.class)
public class KeycloakConfig {

	@Bean
	RestClient.Builder restClientBuilder() {
		return RestClient.builder();
	}

	@Bean(destroyMethod = "close")
	Keycloak keycloak(IdentityProperties properties) {
		IdentityProperties.Keycloak kc = properties.keycloak();
		return KeycloakBuilder.builder()
				.serverUrl(kc.serverUrl())
				.realm(kc.realm())
				.grantType(OAuth2Constants.CLIENT_CREDENTIALS)
				.clientId(kc.adminClientId())
				.clientSecret(kc.adminClientSecret())
				.build();
	}
}