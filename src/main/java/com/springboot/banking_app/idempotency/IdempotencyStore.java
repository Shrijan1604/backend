package com.springboot.banking_app.idempotency;

import java.util.Optional;

public interface IdempotencyStore {
    Optional<CachedResponse> get(String key);

    void put(String key, String endpoint, CachedResponse response, long ttlMinutes);

    boolean tryAcquire(String key);
}
