package com.springboot.banking_app.idempotency;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
@ConditionalOnProperty(name = "app.idempotency.store", havingValue = "redis")
public class RedisIdempotencyStore implements IdempotencyStore {

    private final StringRedisTemplate redisTemplate;

    public RedisIdempotencyStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<CachedResponse> get(String key) {
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        String[] parts = value.split("\\|", 2);
        return Optional.of(new CachedResponse(Integer.parseInt(parts[0]), parts[1]));
    }

    @Override
    public void put(String key, String endpoint, CachedResponse response, long ttlMinutes) {
        String value = response.status() + "|" + response.body();
        redisTemplate.opsForValue().set(key, value, Duration.ofMinutes(ttlMinutes));
    }

    @Override
    public boolean tryAcquire(String key) {
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key + ":lock", "1", Duration.ofMinutes(5));
        return Boolean.TRUE.equals(acquired);
    }
}
