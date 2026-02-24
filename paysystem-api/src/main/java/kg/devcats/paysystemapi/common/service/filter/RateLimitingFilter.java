package kg.devcats.paysystemapi.common.service.filter;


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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter implements Filter {

    private final long capacity;
    private final long periodSeconds;
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimitingFilter(
        @Value("${rate-limit.capacity}") long capacity,
        @Value("${rate-limit.period-seconds}") long periodSeconds) {
        this.capacity = capacity;
        this.periodSeconds = periodSeconds;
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

        System.out.println(key);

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

        long waitSeconds = Math.max(1, probe.getNanosToWaitForRefill() / 1_000_000_000L);

        res.setStatus(429);
        res.setHeader("Retry-After", String.valueOf(waitSeconds));
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"error\":\"TOO_MANY_REQUESTS\"}");
    }
}
