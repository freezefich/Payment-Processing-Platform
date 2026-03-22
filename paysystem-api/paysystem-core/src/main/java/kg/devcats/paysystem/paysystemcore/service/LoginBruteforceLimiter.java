package kg.devcats.paysystem.paysystemcore.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class LoginBruteforceLimiter {

    private static final String PREFIX = "login_attempt:";

    private final RedisService redisService;
    private final int capacity;
    private final long windowSeconds;

    public LoginBruteforceLimiter(
            RedisService redisService,
            @Value("${login-limit.capacity:5}") int capacity,
            @Value("${login-limit.window-seconds:600}") long windowSeconds
    ) {
        this.redisService = redisService;
        this.capacity = capacity;
        this.windowSeconds = windowSeconds;
    }

    public boolean isBlocked(String key) {
        String redisKey = PREFIX + key;
        Long count = redisService.increment(redisKey);

        if (count != null && count == 1) {
            redisService.expire(redisKey, windowSeconds, TimeUnit.SECONDS);
        }

        return count != null && count > capacity;
    }

    public void reset(String key) {
        redisService.delete(PREFIX + key);
    }

    public int getCapacity() {
        return capacity;
    }

    public long getWindowSeconds() {
        return windowSeconds;
    }
}