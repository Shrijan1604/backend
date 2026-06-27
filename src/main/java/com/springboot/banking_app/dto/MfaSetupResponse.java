package com.springboot.banking_app.dto;

public record MfaSetupResponse(String secret, String qrCodeUrl) {
}
