package com.springboot.banking_app.service.external;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final ResilienceConfigService resilienceConfigService;

    public NotificationService(ResilienceConfigService resilienceConfigService) {
        this.resilienceConfigService = resilienceConfigService;
    }

    @CircuitBreaker(name = "notificationService", fallbackMethod = "sendNotificationFallback")
    @RateLimiter(name = "notificationService")
    public Map<String, Object> sendTransactionNotification(String email, String message) {
        if (resilienceConfigService.isSimulateFailureEnabled()) {
            throw new RuntimeException("Simulated notification service failure");
        }
        log.info("Email sent to {}: {}", email, message);
        return Map.of("status", "SENT", "channel", "email");
    }

    @SuppressWarnings("unused")
    public Map<String, Object> sendNotificationFallback(String email, String message, Throwable t) {
        log.warn("Notification fallback triggered for {}: {}", email, t.getMessage());
        return Map.of("status", "FALLBACK", "channel", "email", "message", "Notification queued for later delivery");
    }
}
