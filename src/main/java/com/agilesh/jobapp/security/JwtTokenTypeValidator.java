package com.agilesh.jobapp.security;

import com.agilesh.jobapp.token.TokenType;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

public class JwtTokenTypeValidator implements OAuth2TokenValidator<Jwt> {

    private final TokenType expectedType;

    public JwtTokenTypeValidator(TokenType expectedType) {
        this.expectedType = expectedType;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        Object tokenType = token.getClaim("token_type");
        if (expectedType.name().equals(tokenType)) {
            return OAuth2TokenValidatorResult.success();
        }
        OAuth2Error error = new OAuth2Error(
                "invalid_token",
                "Expected " + expectedType.name() + " token",
                null);
        return OAuth2TokenValidatorResult.failure(error);
    }
}
