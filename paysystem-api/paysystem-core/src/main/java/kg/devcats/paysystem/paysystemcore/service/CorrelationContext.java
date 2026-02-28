package kg.devcats.paysystem.paysystemcore.service;

import org.slf4j.MDC;

public final class CorrelationContext {
    public static final String CORRELATION_ID = "correlationId";

    private CorrelationContext() {}

    public static void set(String id) {
        MDC.put(CORRELATION_ID, id);
    }

    public static String get() {
        return MDC.get(CORRELATION_ID);
    }

    public static void clear() {
        MDC.remove(CORRELATION_ID);
    }
}
