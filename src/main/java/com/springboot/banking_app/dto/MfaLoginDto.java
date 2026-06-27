package com.springboot.banking_app.dto;

public record MfaLoginDto(String mfaToken, int code) {
}
