package kg.devcats.paysystem.paysystemaggregatorapi.config.security.filter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON_VALUE;

public class CustomAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final String secret;
    private final long accessTtlMs;
    private final long refreshTtlMs;

    public CustomAuthenticationFilter(AuthenticationManager authenticationManager,
                                      String secret,
                                      long accessTtlMs,
                                      long refreshTtlMs) {
        this.secret = secret;
        this.accessTtlMs = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;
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
                throw new BadCredentialsException("Email or password is missing");
            }

            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(email, password);

            return getAuthenticationManager().authenticate(token);

        } catch (IOException e) {
            throw new BadCredentialsException("Failed to parse authentication request");
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication authentication) throws IOException {

        UserDetails user = (UserDetails) authentication.getPrincipal();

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
        error.put("message", failed.getMessage());

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), error);
    }
}