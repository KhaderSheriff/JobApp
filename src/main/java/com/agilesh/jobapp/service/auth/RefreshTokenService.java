package com.agilesh.jobapp.service.auth;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agilesh.jobapp.dto.auth.TokenResponseDTO;
import com.agilesh.jobapp.exception.InvalidRefreshTokenException;
import com.agilesh.jobapp.model.RefreshToken;
import com.agilesh.jobapp.repository.RefreshTokenRepo;
import com.agilesh.jobapp.security.jwt.JwtTokenService;

@Service
public class RefreshTokenService {

	private final JwtTokenService tokenService;
	private final RefreshTokenRepo repo;
	private final JwtDecoder refreshTokenDecoder;
	private final UserDetailsService userDetailsService;

	public RefreshTokenService(
			JwtTokenService tokenService,
			RefreshTokenRepo repo,
			@Qualifier("refreshTokenDecoder") JwtDecoder refreshTokenDecoder,
			UserDetailsService userDetailsService) {
		this.tokenService = tokenService;
		this.repo = repo;
		this.refreshTokenDecoder = refreshTokenDecoder;
		this.userDetailsService = userDetailsService;
	}

	@Transactional
	public TokenResponseDTO issueTokens(Authentication authentication) {
		return createTokenPair(authentication);
	}

	@Transactional
	public TokenResponseDTO rotate(String rawRefreshToken) {
		Jwt jwt = decodeRefreshToken(rawRefreshToken);
		RefreshToken stored = requireActiveToken(rawRefreshToken, jwt.getSubject());

		UserDetails user = userDetailsService.loadUserByUsername(jwt.getSubject());
		Authentication authentication = new UsernamePasswordAuthenticationToken(
				user, null, user.getAuthorities());

		TokenResponseDTO response = createTokenPair(authentication);

		stored.setRevoked(true);
		stored.setReplacedByToken(response.refreshToken());
		repo.save(stored);

		return response;
	}

	@Transactional
	public void revoke(String rawRefreshToken) {
		if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
			return;
		}
		repo.findByToken(rawRefreshToken).ifPresent(token -> {
			token.setRevoked(true);
			repo.save(token);
		});
	}

	private TokenResponseDTO createTokenPair(Authentication authentication) {
		String accessToken = tokenService.generateAccessToken(authentication);
		String refreshToken = tokenService.generateRefreshToken(authentication);
		persist(refreshToken, authentication.getName());
		return new TokenResponseDTO(
				accessToken,
				refreshToken,
				"Bearer",
				tokenService.getAccessExpirationSeconds(),
				tokenService.getRefreshExpirationSeconds());
	}

	private Jwt decodeRefreshToken(String rawRefreshToken) {
		try {
			return refreshTokenDecoder.decode(rawRefreshToken);
		} catch (JwtException | IllegalArgumentException ex) {
			throw new InvalidRefreshTokenException("Invalid or expired refresh token");
		}
	}

	private RefreshToken requireActiveToken(String rawRefreshToken, String subject) {
		RefreshToken stored = repo.findByTokenForUpdate(rawRefreshToken)
				.orElseThrow(() -> new InvalidRefreshTokenException("Refresh token is not recognized"));

		if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
			throw new InvalidRefreshTokenException("Refresh token is no longer valid");
		}
		if (!stored.getUsername().equals(subject)) {
			throw new InvalidRefreshTokenException("Refresh token subject mismatch");
		}
		return stored;
	}

	private void persist(String token, String username) {
		Instant now = Instant.now();
		repo.save(RefreshToken.builder()
				.token(token)
				.username(username)
				.createdAt(now)
				.expiresAt(now.plusMillis(tokenService.getRefreshExpirationMillis()))
				.revoked(false)
				.build());
	}
}
