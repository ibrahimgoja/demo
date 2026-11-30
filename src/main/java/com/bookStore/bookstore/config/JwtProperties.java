package com.bookStore.bookstore.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bookstore.jwt")
public record JwtProperties(
		String secret,
		int accessTokenMinutes,
		int refreshTokenDays,
		boolean cookieSecure
) {
}