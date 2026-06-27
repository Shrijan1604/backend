package com.springboot.banking_app.idempotency;

import com.springboot.banking_app.entity.IdempotencyRecord;
import com.springboot.banking_app.repository.IdempotencyRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyStore idempotencyStore;
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    @Value("${app.idempotency.ttl-minutes}")
    private long ttlMinutes;

    public IdempotencyService(IdempotencyStore idempotencyStore,
                              IdempotencyRecordRepository idempotencyRecordRepository) {
        this.idempotencyStore = idempotencyStore;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    public Optional<CachedResponse> findCached(String key) {
        Optional<CachedResponse> cached = idempotencyStore.get(key);
        if (cached.isPresent()) {
            return cached;
        }
        return idempotencyRecordRepository.findById(key)
                .filter(record -> record.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(record -> new CachedResponse(record.getHttpStatus(), record.getResponseBody()));
    }

    @Transactional
    public void store(String key, String endpoint, CachedResponse response) {
        idempotencyStore.put(key, endpoint, response, ttlMinutes);
        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(key);
        record.setEndpoint(endpoint);
        record.setResponseBody(response.body());
        record.setHttpStatus(response.status());
        record.setCreatedAt(LocalDateTime.now());
        record.setExpiresAt(LocalDateTime.now().plusMinutes(ttlMinutes));
        idempotencyRecordRepository.save(record);
    }
}
