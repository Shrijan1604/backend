package com.springboot.banking_app.idempotency;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnProperty(name = "app.idempotency.store", havingValue = "memory", matchIfMissing = true)
public class InMemoryIdempotencyStore implements IdempotencyStore {

    private final ConcurrentHashMap<String, Entry> store = new ConcurrentHashMap<>();

    @Override
    public Optional<CachedResponse> get(String key) {
        Entry entry = store.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (entry.expiresAt < System.currentTimeMillis()) {
            store.remove(key);
            return Optional.empty();
        }
        return Optional.of(entry.response);
    }

    @Override
    public void put(String key, String endpoint, CachedResponse response, long ttlMinutes) {
        long expiresAt = System.currentTimeMillis() + Duration.ofMinutes(ttlMinutes).toMillis();
        store.put(key, new Entry(response, expiresAt));
    }

    @Override
    public boolean tryAcquire(String key) {
        long expiresAt = System.currentTimeMillis() + Duration.ofMinutes(5).toMillis();
        return store.putIfAbsent(key + ":lock", new Entry(null, expiresAt)) == null;
    }

    private record Entry(CachedResponse response, long expiresAt) {
    }
}
