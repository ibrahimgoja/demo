package com.bookStore.bookstore.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class JwtConverter {

	@Bean
	JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(JwtConverter::keycloakAuthorities);
		return converter;
	}

	private static Collection<GrantedAuthority> keycloakAuthorities(Jwt jwt) {
		List<GrantedAuthority> authorities = new ArrayList<>();
		collectRoles(jwt.getClaim("realm_access"), authorities);
		Object clients = jwt.getClaim("resource_access");
		if (clients instanceof Map<?, ?> clientMap) {
			clientMap.values().forEach(entry -> collectRoles(entry, authorities));
		}
		return authorities;
	}

	private static void collectRoles(Object accessClaim, List<GrantedAuthority> authorities) {
		if (!(accessClaim instanceof Map<?, ?> access)) {
			return;
		}
		if (!(access.get("roles") instanceof Collection<?> roles)) {
			return;
		}
		for (Object role : roles) {
			if (role instanceof String name && isAppRole(name)) {
				authorities.add(new SimpleGrantedAuthority("ROLE_" + name));
			}
		}
	}

	private static boolean isAppRole(String role) {
		return !role.startsWith("default-roles-")
				&& !role.startsWith("offline_")
				&& !role.startsWith("uma_");
	}
}