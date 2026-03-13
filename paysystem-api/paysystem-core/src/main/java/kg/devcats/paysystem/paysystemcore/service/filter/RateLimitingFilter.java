package kg.devcats.paysystem.paysystemcore.service.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter implements Filter {

    private final long capacity;
    private final long periodSeconds;
    private final SystemLogService systemLogService;

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> lastLogged = new ConcurrentHashMap<>();

    private static final long LOG_COOLDOWN_MS = 5_000;

    public RateLimitingFilter(
            @Value("${rate-limit.capacity}") long capacity,
            @Value("${rate-limit.period-seconds}") long periodSeconds,
            SystemLogService systemLogService
    ) {
        this.capacity = capacity;
        this.periodSeconds = periodSeconds;
        this.systemLogService = systemLogService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String xForwardedFor = req.getHeader("X-Forwarded-For");
        String ip = (xForwardedFor != null && !xForwardedFor.isBlank())
                ? xForwardedFor.split(",")[0].trim()
                : req.getRemoteAddr();

        String path = req.getRequestURI();
        String key;
        if (path.startsWith("/api/payments")) {
            key = ip + ":payments";
        } else if (path.startsWith("/api/auth")) {
            key = ip + ":auth";
        } else {
            key = ip + ":other";
        }

        Bucket bucket = buckets.computeIfAbsent(key, k -> {
            Bandwidth limit = Bandwidth.builder()
                    .capacity(capacity)
                    .refillIntervally(capacity, Duration.ofSeconds(periodSeconds))
                    .build();
            return Bucket.builder().addLimit(limit).build();
        });

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        res.setHeader("X-Rate-Limit-Limit", String.valueOf(capacity));
        res.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));

        if (probe.isConsumed()) {
            chain.doFilter(request, response);
            return;
        }

        long waitSeconds = Math.max(1,
                (probe.getNanosToWaitForRefill() + 999_999_999L) / 1_000_000_000L
        );

        logRateLimitExceededIfNeeded(key, ip, req.getMethod(), req.getRequestURI(), waitSeconds);

        res.setStatus(429);
        res.setHeader("Retry-After", String.valueOf(waitSeconds));
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"error\":\"TOO_MANY_REQUESTS\"}");
    }

    private void logRateLimitExceededIfNeeded(String key,
                                              String ip,
                                              String method,
                                              String url,
                                              long waitSeconds) {

        long nowMs = System.currentTimeMillis();
        Long last = lastLogged.get(key);

        if (last != null && (nowMs - last) < LOG_COOLDOWN_MS) {
            return;
        }
        lastLogged.put(key, nowMs);

        OffsetDateTime now = OffsetDateTime.now();

        String message = "Rate limit exceeded: ip=%s method=%s url=%s key=%s retryAfter=%ds"
                .formatted(ip, method, url, key, waitSeconds);

        SystemLogEntity log = SystemLogEntity.builder()
                .operation("RATE_LIMIT_EXCEEDED")
                .level("WARN")
                .message(message)
                .clientIp(ip)
                .requestMethod(method)
                .requestUrl(url)
                .responseStatus(429)
                .requestTime(now)
                .responseTime(now)
                .responseTimeMs(0)
                .build();

        systemLogService.save(log);
    }
}