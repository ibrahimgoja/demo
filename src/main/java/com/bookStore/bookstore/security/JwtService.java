package com.bookStore.bookstore.security;

import com.bookStore.bookstore.config.JwtProperties;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.models.entity.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {

	public static final String ACCESS_COOKIE = "access_token";
	public static final String REFRESH_COOKIE = "refresh_token";

	private static final String CLAIM_USERNAME = "username";
	private static final String CLAIM_ROLE = "role";
	private static final String CLAIM_TYPE = "type";
	private static final String TYPE_ACCESS = "access";
	private static final String TYPE_REFRESH = "refresh";

	private final JwtProperties properties;
	private final SecretKey key;

	public JwtService(JwtProperties properties) {
		this.properties = properties;
		this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
	}

	public String createAccessToken(UserEntity user) {
		return buildToken(user, TYPE_ACCESS, properties.accessTokenMinutes(), ChronoUnit.MINUTES);
	}

	public String createRefreshToken(UserEntity user) {
		return buildToken(user, TYPE_REFRESH, properties.refreshTokenDays(), ChronoUnit.DAYS);
	}

	public Claims parseAccessToken(String token) {
		return parseTypedToken(token, TYPE_ACCESS);
	}

	public Claims parseRefreshToken(String token) {
		return parseTypedToken(token, TYPE_REFRESH);
	}

	public UUID userIdFrom(Claims claims) {
		return UUID.fromString(claims.getSubject());
	}

	public String usernameFrom(Claims claims) {
		return claims.get(CLAIM_USERNAME, String.class);
	}

	public UserRole roleFrom(Claims claims) {
		return UserRole.valueOf(claims.get(CLAIM_ROLE, String.class));
	}

	public void writeAuthCookies(HttpServletResponse response, UserEntity user) {
		response.addHeader("Set-Cookie", buildCookie(ACCESS_COOKIE, createAccessToken(user),
				Duration.ofMinutes(properties.accessTokenMinutes())).toString());
		response.addHeader("Set-Cookie", buildCookie(REFRESH_COOKIE, createRefreshToken(user),
				Duration.ofDays(properties.refreshTokenDays())).toString());
	}

	public void clearAuthCookies(HttpServletResponse response) {
		response.addHeader("Set-Cookie", buildCookie(ACCESS_COOKIE, "", Duration.ZERO).toString());
		response.addHeader("Set-Cookie", buildCookie(REFRESH_COOKIE, "", Duration.ZERO).toString());
	}

	public Optional<String> readCookie(HttpServletRequest request, String name) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return Optional.empty();
		}
		return Arrays.stream(cookies)
				.filter(cookie -> name.equals(cookie.getName()))
				.map(Cookie::getValue)
				.findFirst();
	}

	private Claims parseTypedToken(String token, String expectedType) {
		Claims claims = Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
		if (!expectedType.equals(claims.get(CLAIM_TYPE, String.class))) {
			throw new JwtException("Unexpected token type");
		}
		return claims;
	}

	private String buildToken(UserEntity user, String type, long amount, ChronoUnit unit) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(user.getId().toString())
				.claim(CLAIM_USERNAME, user.getUsername())
				.claim(CLAIM_ROLE, user.getRole().name())
				.claim(CLAIM_TYPE, type)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(amount, unit)))
				.signWith(key)
				.compact();
	}

	private ResponseCookie buildCookie(String name, String value, Duration maxAge) {
		return ResponseCookie.from(name, value)
				.httpOnly(true)
				.secure(properties.cookieSecure())
				.path("/")
				.sameSite("Lax")
				.maxAge(maxAge)
				.build();
	}
}