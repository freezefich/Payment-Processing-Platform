package kg.devcats.paysystem.paysystemaggregatorapi.config.security.filter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.config.security.CustomUserDetails;
import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON_VALUE;

public class CustomRefreshFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final String secret;
    private final long accessTtlMs;
    private final long refreshTtlMs;
    private final ObjectMapper objectMapper;

    public CustomRefreshFilter(UserRepository userRepository,
                               String secret,
                               long accessTtlMs,
                               long refreshTtlMs,
                               ObjectMapper objectMapper
                               ) {
        this.userRepository = userRepository;
        this.secret = secret;
        this.accessTtlMs = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"/api/auth/refresh".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            @SuppressWarnings("unchecked")
            Map<String, String> body = objectMapper.readValue(request.getInputStream(), Map.class);
            String refreshToken = body.get("refreshToken");

            if (refreshToken == null || refreshToken.isBlank()) {
                throw new IllegalArgumentException("Refresh token is missing");
            }

            Algorithm algorithm = Algorithm.HMAC256(secret.getBytes());
            DecodedJWT decoded = JWT.require(algorithm).build().verify(refreshToken);

            String type = decoded.getClaim("type").asString();
            if (!"refresh".equals(type)) {
                throw new IllegalArgumentException("Token is not refresh");
            }

            String email = decoded.getSubject();
            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException("Refresh token has no subject");
            }

            User user = userRepository.findByEmailWithRoles(email)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));

            CustomUserDetails cud = new CustomUserDetails(user);

            Date now = new Date();
            String[] roles = cud.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .toArray(String[]::new);

            String newAccessToken = JWT.create()
                    .withSubject(email)
                    .withIssuedAt(now)
                    .withExpiresAt(new Date(now.getTime() + accessTtlMs))
                    .withIssuer(request.getRequestURL().toString())
                    .withClaim("type", "access")
                    .withArrayClaim("roles", roles)
                    .sign(algorithm);

            String newRefreshToken = JWT.create()
                    .withSubject(email)
                    .withJWTId(UUID.randomUUID().toString()) // rotation
                    .withIssuedAt(now)
                    .withExpiresAt(new Date(now.getTime() + refreshTtlMs))
                    .withIssuer(request.getRequestURL().toString())
                    .withClaim("type", "refresh")
                    .sign(algorithm);

            Map<String, Object> payload = new HashMap<>();
            payload.put("accessToken", newAccessToken);
            payload.put("refreshToken", newRefreshToken);
            payload.put("accessExpiresInSeconds", accessTtlMs / 1000);
            payload.put("refreshExpiresInSeconds", refreshTtlMs / 1000);

            response.setStatus(HttpStatus.OK.value());
            response.setContentType(APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(), payload);

        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Unauthorized");
            err.put("message", e.getMessage());

            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(), err);
        }
    }
}