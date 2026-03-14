package kg.devcats.paysystem.paysystemadminapi.config.security.filter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.devcats.paysystem.paysystemadminapi.user.service.UserLoginTracker;
import kg.devcats.paysystem.paysystemcore.service.LoginBruteforceLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.*;

import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON_VALUE;

public class CustomAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final String secret;
    private final long accessTtlMs;
    private final long refreshTtlMs;

    private final LoginBruteforceLimiter loginLimiter;
    private final UserLoginTracker userLoginTracker;

    public CustomAuthenticationFilter(AuthenticationManager authenticationManager,
                                      String secret,
                                      long accessTtlMs,
                                      long refreshTtlMs,
                                      LoginBruteforceLimiter loginLimiter,
                                      UserLoginTracker userLoginTracker) {
        this.secret = secret;
        this.accessTtlMs = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;
        this.loginLimiter = loginLimiter;
        this.userLoginTracker = userLoginTracker;
        setAuthenticationManager(authenticationManager);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response)
            throws AuthenticationException {
        try {
            String email;
            String password;

            String contentType = request.getContentType();

            if (contentType != null && contentType.toLowerCase().contains(APPLICATION_JSON_VALUE)) {
                @SuppressWarnings("unchecked")
                Map<String, String> credentials = new ObjectMapper()
                        .readValue(request.getInputStream(), Map.class);

                email = credentials.get("email");
                password = credentials.get("password");
            } else {
                email = request.getParameter("email");
                password = request.getParameter("password");
            }

            if (email == null || email.isBlank() || password == null || password.isBlank()) {
                throw new BadCredentialsException("Invalid credentials");
            }

            String ip = resolveClientIp(request);
            String key = buildLimiterKey(email, ip);

            ConsumptionProbe probe = loginLimiter.tryConsume(key);

            response.setHeader("X-Login-Rate-Limit-Limit", String.valueOf(loginLimiter.getCapacity()));
            response.setHeader("X-Login-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));

            if (!probe.isConsumed()) {
                long waitSeconds = Math.max(1,
                        (probe.getNanosToWaitForRefill() + 999_999_999L) / 1_000_000_000L
                );

                writeTooManyAttempts(response, waitSeconds);
                return null;
            }

            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(email, password);

            return getAuthenticationManager().authenticate(token);

        } catch (IOException e) {
            throw new BadCredentialsException("Invalid credentials");
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication authentication) throws IOException {

        UserDetails user = (UserDetails) authentication.getPrincipal();

        userLoginTracker.updateLastLogin(user.getUsername());

        Algorithm algorithm = Algorithm.HMAC256(secret.getBytes());
        Date now = new Date();

        String[] roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toArray(String[]::new);

        String accessToken = JWT.create()
                .withSubject(user.getUsername())
                .withIssuedAt(now)
                .withExpiresAt(new Date(now.getTime() + accessTtlMs))
                .withIssuer(request.getRequestURL().toString())
                .withClaim("type", "access")
                .withArrayClaim("roles", roles)
                .sign(algorithm);

        String refreshToken = JWT.create()
                .withSubject(user.getUsername())
                .withJWTId(UUID.randomUUID().toString())
                .withIssuedAt(now)
                .withExpiresAt(new Date(now.getTime() + refreshTtlMs))
                .withIssuer(request.getRequestURL().toString())
                .withClaim("type", "refresh")
                .sign(algorithm);

        Map<String, Object> payload = new HashMap<>();
        payload.put("accessToken", accessToken);
        payload.put("refreshToken", refreshToken);
        payload.put("expiresInSeconds", accessTtlMs  / 1000);
        payload.put("refreshExpiresInSeconds", refreshTtlMs / 1000);

        response.setStatus(HttpStatus.OK.value());
        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), payload);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
                                              HttpServletResponse response,
                                              AuthenticationException failed) throws IOException {

        Map<String, Object> error = new HashMap<>();
        error.put("error", "Unauthorized");
        error.put("message", "Invalid credentials");

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), error);
    }

    private static void writeTooManyAttempts(HttpServletResponse response, long waitSeconds) throws IOException {
        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(waitSeconds));
        response.setContentType(APPLICATION_JSON_VALUE);

        Map<String, Object> body = new HashMap<>();
        body.put("error", "TOO_MANY_ATTEMPTS");
        body.put("message", "Too many login attempts. Try later.");
        body.put("retryAfterSeconds", waitSeconds);

        new ObjectMapper().writeValue(response.getOutputStream(), body);
    }

    private static String resolveClientIp(HttpServletRequest req) {
        String xForwardedFor = req.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }

    private static String buildLimiterKey(String email, String ip) {
        return email.trim().toLowerCase() + "|" + ip;
    }
}