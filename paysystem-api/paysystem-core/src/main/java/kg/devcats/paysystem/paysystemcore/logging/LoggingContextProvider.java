package kg.devcats.paysystem.paysystemcore.logging;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class LoggingContextProvider {

    public String resolveActor() {
        var ctx = SecurityContextHolder.getContext();
        if (ctx.getAuthentication() == null || !ctx.getAuthentication().isAuthenticated())
            return "anonymous";
        return ctx.getAuthentication().getName();
    }

    public String resolveClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
