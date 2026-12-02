package com.agilesh.jobapp.token;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponseDTO {

    private String accessToken;

    private String refreshToken;

    private String tokenType;

    private long expiresIn;

    private long refreshExpiresIn;
}
