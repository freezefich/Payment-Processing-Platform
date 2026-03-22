package kg.devcats.paysystem.paysystemaggregatorapi.config.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.ClientLookupService;
import kg.devcats.paysystem.paysystemaggregatorapi.service.IpWhitelistService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class IpWhitelistFilter extends OncePerRequestFilter {

    private final IpWhitelistService ipWhitelistService;
    private final ClientLookupService clientLookupService;

    public IpWhitelistFilter(IpWhitelistService ipWhitelistService,
                             ClientLookupService clientLookupService) {
        this.ipWhitelistService = ipWhitelistService;
        this.clientLookupService = clientLookupService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String clientIp = extractClientIp(request);
        String username = extractUsernameFromBasicAuth(request);

        if (username == null || username.isBlank()) {
            writeForbidden(response, clientIp, "Access denied: client credentials not found");
            return;
        }

            Long clientId = clientLookupService.findClientIdByUsername(username);

        if (clientId == null) {
            writeForbidden(response, clientIp, "Access denied: client not found");
            return;
        }

        boolean allowed = ipWhitelistService.isAllowed(clientId, clientIp);

        if (!allowed) {
            writeForbidden(response, clientIp, "Access denied: IP is not whitelisted");
            return;
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/ws/") || path.equals("/ws");
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");

        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }

    private String extractUsernameFromBasicAuth(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return null;
        }

        try {
            String base64Credentials = authHeader.substring(6);
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            String credentials = new String(decodedBytes, StandardCharsets.UTF_8);

            int separatorIndex = credentials.indexOf(':');
            if (separatorIndex < 0) {
                return null;
            }

            return credentials.substring(0, separatorIndex);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void writeForbidden(HttpServletResponse response, String clientIp, String message) throws IOException {
        response.resetBuffer();
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {
                  "status": 403,
                  "error": "Forbidden",
                  "message": "%s",
                  "ip": "%s"
                }
                """.formatted(message, clientIp));
        response.flushBuffer();
    }
}