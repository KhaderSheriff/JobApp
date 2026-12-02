package com.agilesh.jobapp.dto.auth;

public record TokenResponseDTO(
		String accessToken,
		String refreshToken,
		String tokenType,
		long expiresIn,
		long refreshExpiresIn) {
}
