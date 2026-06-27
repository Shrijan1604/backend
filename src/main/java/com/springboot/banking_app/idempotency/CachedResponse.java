package com.springboot.banking_app.idempotency;

public record CachedResponse(int status, String body) {
}
