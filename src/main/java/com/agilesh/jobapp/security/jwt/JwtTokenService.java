package com.agilesh.jobapp.security.jwt;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final long accessExpirationMs;

    public JwtTokenService(JwtEncoder jwtEncoder,
            @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs) {
        this.jwtEncoder = jwtEncoder;
        this.accessExpirationMs = accessExpirationMs;
    }

    public String generateToken(UserDetails user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(accessExpirationMs);

        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.startsWith("ROLE_") ? authority.substring(5) : authority)
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("jobapp")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getUsername())
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getAccessExpirationSeconds() {
        return accessExpirationMs / 1000;
    }
}
