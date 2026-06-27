package com.springboot.banking_app.service.external;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class PaymentGatewayService {

    private static final Logger log = LoggerFactory.getLogger(PaymentGatewayService.class);

    private final ResilienceConfigService resilienceConfigService;

    public PaymentGatewayService(ResilienceConfigService resilienceConfigService) {
        this.resilienceConfigService = resilienceConfigService;
    }

    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "processPaymentFallback")
    @RateLimiter(name = "paymentGateway")
    public Map<String, Object> processPayment(double amount, Long fromAccountId, Long toAccountId) {
        if (resilienceConfigService.isSimulateFailureEnabled()) {
            throw new RuntimeException("Simulated payment gateway failure");
        }
        log.info("Payment processed via external gateway: {} from {} to {}", amount, fromAccountId, toAccountId);
        return Map.of(
                "status", "SUCCESS",
                "transactionRef", UUID.randomUUID().toString(),
                "message", "Payment authorized by external gateway"
        );
    }

    @SuppressWarnings("unused")
    public Map<String, Object> processPaymentFallback(double amount, Long fromAccountId, Long toAccountId, Throwable t) {
        log.warn("Payment gateway fallback triggered: {}", t.getMessage());
        return Map.of(
                "status", "FALLBACK",
                "transactionRef", UUID.randomUUID().toString(),
                "message", "Payment queued for retry — external gateway unavailable"
        );
    }
}
