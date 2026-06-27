package com.springboot.banking_app.idempotency;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class IdempotencyFilter extends OncePerRequestFilter {

    private static final Set<String> IDEMPOTENT_METHODS = Set.of(
            HttpMethod.POST.name(),
            HttpMethod.PUT.name()
    );

    private final IdempotencyService idempotencyService;

    @Value("${app.idempotency.ttl-minutes}")
    private long ttlMinutes;

    public IdempotencyFilter(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.contains("/transfer")
                && !path.contains("/withdraw")
                && !path.contains("/deposit");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!IDEMPOTENT_METHODS.contains(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String idempotencyKey = request.getHeader("Idempotency-Key");
        if (!StringUtils.hasText(idempotencyKey)) {
            filterChain.doFilter(request, response);
            return;
        }

        var cached = idempotencyService.findCached(idempotencyKey);
        if (cached.isPresent()) {
            CachedResponse cachedResponse = cached.get();
            response.setStatus(cachedResponse.status());
            response.setContentType("application/json");
            response.getWriter().write(cachedResponse.body());
            return;
        }

        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, wrappedResponse);

        byte[] body = wrappedResponse.getContentAsByteArray();
        if (wrappedResponse.getStatus() >= 200 && wrappedResponse.getStatus() < 300 && body.length > 0) {
            String responseBody = new String(body, StandardCharsets.UTF_8);
            idempotencyService.store(idempotencyKey, request.getRequestURI(),
                    new CachedResponse(wrappedResponse.getStatus(), responseBody));
        }
        wrappedResponse.copyBodyToResponse();
    }
}
