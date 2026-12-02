package com.agilesh.jobapp.dto.auth;

public record TokenResponseDTO(String accessToken, String tokenType, long expiresIn) {
}
