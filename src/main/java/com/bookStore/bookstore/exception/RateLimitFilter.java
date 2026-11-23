package com.bookStore.bookstore.exception;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

	private static final JsonMapper JSON =
			JsonMapper.builder().addModule(new JavaTimeModule()).build();

	@Value("${bookstore.rate-limit.enabled:true}")
	private boolean enabled;

	@Value("${bookstore.rate-limit.requests-per-minute:100}")
	private int requestsPerMinute;

	private final Map<String, Bucket> bucketsPerIp = new ConcurrentHashMap<>();

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		if (!enabled) {
			return true;
		}
		return !request.getRequestURI().startsWith("/api/");
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		String ip = request.getRemoteAddr();
		int limit = Math.max(1, requestsPerMinute);

		Bucket bucket = bucketsPerIp.computeIfAbsent(
				ip, ignored -> createBucket(limit));

		if (!bucket.tryConsume(1)) {
			response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			var body = new ApiErrorResponse(
					429, "Too many requests", request.getRequestURI(), null);
			JSON.writeValue(response.getOutputStream(), body);
			return;
		}

		chain.doFilter(request, response);
	}

	private static Bucket createBucket(int requestsPerMinute) {
		Bandwidth limit = Bandwidth.classic(
				requestsPerMinute,
				Refill.greedy(requestsPerMinute, Duration.ofMinutes(1)));
		return Bucket.builder().addLimit(limit).build();
	}
}