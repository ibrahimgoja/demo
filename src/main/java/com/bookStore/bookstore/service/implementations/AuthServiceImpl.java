package com.bookStore.bookstore.service.implementations;

import com.bookStore.bookstore.models.dto.auth.AuthSessionResponse;
import com.bookStore.bookstore.models.dto.auth.LoginRequest;
import com.bookStore.bookstore.models.entity.UserEntity;
import com.bookStore.bookstore.repository.UserRepository;
import com.bookStore.bookstore.security.BookstoreUserDetails;
import com.bookStore.bookstore.security.JwtService;
import com.bookStore.bookstore.service.AuthService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;

	@Override
	public AuthSessionResponse login(LoginRequest request, HttpServletResponse response) {
		Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.username(), request.password()));
		} catch (org.springframework.security.core.AuthenticationException ex) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
		}
		BookstoreUserDetails principal = (BookstoreUserDetails) authentication.getPrincipal();
		UserEntity user = userRepository.findById(principal.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
		jwtService.writeAuthCookies(response, user);
		return new AuthSessionResponse(user.getUsername(), user.getRole());
	}

	@Override
	public AuthSessionResponse refresh(HttpServletRequest request, HttpServletResponse response) {
		String refreshToken = jwtService.readCookie(request, JwtService.REFRESH_COOKIE)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token missing"));
		try {
			var claims = jwtService.parseRefreshToken(refreshToken);
			UserEntity user = userRepository.findById(jwtService.userIdFrom(claims))
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
			jwtService.writeAuthCookies(response, user);
			return new AuthSessionResponse(user.getUsername(), user.getRole());
		} catch (JwtException | IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
		}
	}

	@Override
	public void logout(HttpServletResponse response) {
		jwtService.clearAuthCookies(response);
	}
}