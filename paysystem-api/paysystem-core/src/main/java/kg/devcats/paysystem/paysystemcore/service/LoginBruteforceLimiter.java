package kg.devcats.paysystem.paysystemcore.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginBruteforceLimiter {

    private final int capacity;
    private final Duration window;

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public LoginBruteforceLimiter(
            @Value("${login-limit.capacity:5}") int capacity,
            @Value("${login-limit.window-seconds:600}") long windowSeconds
    ) {
        this.capacity = capacity;
        this.window = Duration.ofSeconds(windowSeconds);
    }

    public ConsumptionProbe tryConsume(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> newBucket());
        return bucket.tryConsumeAndReturnRemaining(1);
    }
    
    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillIntervally(capacity, window)
                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    public int getCapacity() {
        return capacity;
    }
}