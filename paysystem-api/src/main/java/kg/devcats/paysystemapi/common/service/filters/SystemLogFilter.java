package kg.devcats.paysystemapi.common.service.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.devcats.paysystemapi.common.service.CorrelationContext;
import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.persistence.entity.SystemLogEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SystemLogFilter extends OncePerRequestFilter {

    private final SystemLogService systemLogService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String correlationId = UUID.randomUUID().toString();
        CorrelationContext.set(correlationId);

        var req = new ContentCachingRequestWrapper(request, 4096);
        var res = new ContentCachingResponseWrapper(response);

        OffsetDateTime startTime = OffsetDateTime.now();
        long start = System.currentTimeMillis();

        Throwable error = null;

        try {
            filterChain.doFilter(req, res);
        } catch (Throwable ex) {
            error = ex;
            throw ex;
        } finally {
            long ms = (int) (System.currentTimeMillis() - start);
            OffsetDateTime endTime = OffsetDateTime.now();

            String actor = resolveActor(); // из SecurityContext
            String ip = resolveClientIp(request);

            String requestBody = safeBody(req.getContentAsByteArray(), request.getCharacterEncoding());
            String responseBody = safeBody(res.getContentAsByteArray(), response.getCharacterEncoding());

            Integer status = res.getStatus();

            SystemLogEntity log = SystemLogEntity.builder()
                    .operation("HTTP_REQUEST")
                    .level(error == null ? "INFO" : "ERROR")
                    .message(buildMessage(request, status, ms, error))
                    .actor(actor)
                    .clientIp(ip)
                    .requestMethod(request.getMethod())
                    .requestUrl(request.getRequestURI())
                    .requestBody(truncate(requestBody, 2000))
                    .responseStatus(status)
                    .responseBody(truncate(responseBody, 2000))
                    .requestTime(startTime)
                    .responseTime(endTime)
                    .responseTimeMs((int) ms)
                    .errorMessage(error != null ? truncate(error.getMessage(), 500) : null)
                    .stackTrace(error != null ? truncate(stackTrace(error), 3000) : null)
                    .build();

            // Сохраняем в БД (REQUIRES_NEW, чтобы не откатилось)
            systemLogService.save(log);

            // обязательно!
            res.copyBodyToResponse();
        }
    }

    private static String stripNul(String s) {
        return s == null ? null : s.replace("\u0000", "");
    }

    private static String safeBody(byte[] bytes, String encoding) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            String s = new String(bytes, encoding != null ? encoding : StandardCharsets.UTF_8.name());
            return stripNul(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        s = stripNul(s);
        return s.length() <= max ? s : s.substring(0, max);
    }


    private static String stackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private static String buildMessage(HttpServletRequest req, int status, long ms, Throwable ex) {
        if (ex == null) return req.getMethod() + " " + req.getRequestURI() + " -> " + status + " (" + ms + "ms)";
        return req.getMethod() + " " + req.getRequestURI() + " -> ERROR (" + ms + "ms): " + ex.getClass().getSimpleName();
    }

    private static String resolveClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return request.getRemoteAddr();
    }

    private static String resolveActor() {
        var ctx = SecurityContextHolder.getContext();
        if (ctx == null || ctx.getAuthentication() == null || !ctx.getAuthentication().isAuthenticated()) return "anonymous";
        return ctx.getAuthentication().getName();
    }
}
