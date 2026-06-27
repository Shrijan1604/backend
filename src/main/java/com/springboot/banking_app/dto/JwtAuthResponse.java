package com.springboot.banking_app.dto;

public record JwtAuthResponse(
        String accessToken,
        String tokenType,
        boolean mfaRequired,
        String mfaToken
) {
    public JwtAuthResponse(String accessToken, String tokenType) {
        this(accessToken, tokenType, false, null);
    }
}
