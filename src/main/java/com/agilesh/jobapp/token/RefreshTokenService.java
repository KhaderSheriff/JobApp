package com.agilesh.jobapp.token;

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

import com.agilesh.jobapp.security.InvalidRefreshTokenException;
import com.agilesh.jobapp.security.JwtTokenService;

@Service
public class RefreshTokenService {

    private final JwtTokenService tokenService;
    private final RefreshTokenRepo repo;
    private final JwtDecoder refreshTokenDecoder;
    private final UserDetailsService userDetailsService;

    public RefreshTokenService(JwtTokenService tokenService,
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
        String accessToken = tokenService.generateAccessToken(authentication);
        String refreshToken = tokenService.generateRefreshToken(authentication);
        persist(refreshToken, authentication.getName());
        return toResponse(accessToken, refreshToken);
    }

    @Transactional
    public TokenResponseDTO rotate(String rawRefreshToken) {
        Jwt jwt;
        try {
            jwt = refreshTokenDecoder.decode(rawRefreshToken);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidRefreshTokenException("Invalid or expired refresh token");
        }

        RefreshToken stored = repo.findByToken(rawRefreshToken)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token is not recognized"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException("Refresh token is no longer valid");
        }

        UserDetails user = userDetailsService.loadUserByUsername(jwt.getSubject());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities());

        String accessToken = tokenService.generateAccessToken(authentication);
        String newRefreshToken = tokenService.generateRefreshToken(authentication);

        stored.setRevoked(true);
        stored.setReplacedByToken(newRefreshToken);
        repo.save(stored);

        persist(newRefreshToken, user.getUsername());

        return toResponse(accessToken, newRefreshToken);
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

    @Transactional
    public void revokeAll(String username) {
        repo.findByUsernameAndRevokedFalse(username).forEach(token -> {
            token.setRevoked(true);
            repo.save(token);
        });
    }

    private void persist(String token, String username) {
        Instant now = Instant.now();
        RefreshToken entity = RefreshToken.builder()
                .token(token)
                .username(username)
                .createdAt(now)
                .expiresAt(now.plusMillis(tokenService.getRefreshExpirationMillis()))
                .revoked(false)
                .build();
        repo.save(entity);
    }

    private TokenResponseDTO toResponse(String accessToken, String refreshToken) {
        return new TokenResponseDTO(
                accessToken,
                refreshToken,
                "Bearer",
                tokenService.getAccessExpirationSeconds(),
                tokenService.getRefreshExpirationSeconds());
    }
}
