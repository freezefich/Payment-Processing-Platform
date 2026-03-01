package kg.devcats.paysystem.paysystemaggregatorapi.config.security.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtHelper {

    private final String secret;
    private final long accessTtlMs;
    private final long refreshTtlMs;
    private final long resetTtlMs;

    public JwtHelper(@Value("${jwt.secret}") String secret,
                     @Value("${jwt.access-ttl}") long accessTtlMs,
                     @Value("${jwt.refresh-ttl}") long refreshTtlMs,
                     @Value("${jwt.reset-ttl}") long resetTtlMs) {
        this.secret = secret;
        this.accessTtlMs = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;
        this.resetTtlMs = resetTtlMs;
    }

    public long getAccessTtlMs() {
        return accessTtlMs;
    }

    public String issueAccess(String subject) {
        return issue(subject, accessTtlMs, "access");
    }

    public String issueRefresh(String subject) {
        return issue(subject, refreshTtlMs, "refresh");
    }

    public String issueReset(String subject) {
        return issue(subject, resetTtlMs, "pwd_reset");
    }

    public String verifyAndGetSubjectByType(String token, String expectedType) {
        DecodedJWT jwt = verify(token);

        String type = jwt.getClaim("type").asString();
        if (!expectedType.equals(type)) {
            throw new IllegalArgumentException("Invalid token type");
        }

        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Invalid token subject");
        }

        return subject;
    }

    private DecodedJWT verify(String token) {
        Algorithm algorithm = Algorithm.HMAC256(secret.getBytes());
        JWTVerifier verifier = JWT.require(algorithm).build();
        return verifier.verify(token);
    }

    private String issue(String subject, long ttlMs, String type) {
        Algorithm algorithm = Algorithm.HMAC256(secret.getBytes());
        Date now = new Date();

        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(now)
                .withExpiresAt(new Date(now.getTime() + ttlMs))
                .withClaim("type", type)
                .sign(algorithm);
    }
}
