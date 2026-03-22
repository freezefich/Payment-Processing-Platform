package kg.devcats.paysystem.paysystemcore.service.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import kg.devcats.paysystem.paysystemcore.service.RedisService;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimitingFilter implements Filter {

    private static final String PREFIX = "rate:";
    private static final long LOG_COOLDOWN_MS = 5_000;

    private final long capacity;
    private final long periodSeconds;
    private final SystemLogService systemLogService;
    private final RedisService redisService;

    private final ConcurrentHashMap<String, Long> lastLogged = new ConcurrentHashMap<>();

    public RateLimitingFilter(
            @Value("${rate-limit.capacity}") long capacity,
            @Value("${rate-limit.period-seconds}") long periodSeconds,
            SystemLogService systemLogService,
            RedisService redisService
    ) {
        this.capacity = capacity;
        this.periodSeconds = periodSeconds;
        this.systemLogService = systemLogService;
        this.redisService = redisService;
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
        String suffix = path.startsWith("/api/payments") ? "payments"
                : path.startsWith("/api/auth") ? "auth"
                : "other";

        String redisKey = PREFIX + ip + ":" + suffix;

        Long count = redisService.increment(redisKey);

        if (count != null && count == 1) {
            redisService.expire(redisKey, periodSeconds, TimeUnit.SECONDS);
        }

        long remaining = count == null ? 0 : Math.max(0, capacity - count);

        res.setHeader("X-Rate-Limit-Limit", String.valueOf(capacity));
        res.setHeader("X-Rate-Limit-Remaining", String.valueOf(remaining));

        if (count == null || count <= capacity) {
            chain.doFilter(request, response);
            return;
        }

        logRateLimitExceededIfNeeded(redisKey, ip, req.getMethod(), req.getRequestURI(), periodSeconds);

        res.setStatus(429);
        res.setHeader("Retry-After", String.valueOf(periodSeconds));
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