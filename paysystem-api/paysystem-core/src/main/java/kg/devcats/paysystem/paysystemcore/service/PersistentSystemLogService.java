package kg.devcats.paysystem.paysystemcore.service;

import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.SystemLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.OffsetDateTime;

@Service
public class PersistentSystemLogService implements SystemLogService {

    private static final int MAX_ACTOR_LENGTH = 255;
    private static final int MAX_MESSAGE_LENGTH = 500;
    private static final int MAX_STACK_TRACE_LENGTH = 3000;
    private static final int MAX_ERROR_MESSAGE_LENGTH = 500;
    private static final int MAX_REQUEST_BODY_LENGTH = 2000;
    private static final int MAX_RESPONSE_BODY_LENGTH = 2000;
    private static final int MAX_REQUEST_URL_LENGTH = 500;

    private static final String INFO = "INFO";
    private static final String WARN = "WARN";
    private static final String ERROR = "ERROR";
    private static final String UNKNOWN = "UNKNOWN";


    private final SystemLogRepository repository;

    public PersistentSystemLogService(SystemLogRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SystemLogEntity save(SystemLogEntity log) {
        if (log.getOperation() == null || log.getOperation().isBlank()) {
            log.setOperation(UNKNOWN);
        }
        if (log.getLevel() == null || log.getLevel().isBlank()) {
            log.setLevel(INFO);
        }
        if (log.getRequestTime() == null) {
            log.setRequestTime(OffsetDateTime.now());
        }
        enrich(log);
        truncateFields(log);
        return repository.save(log);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void info(String operation,
                     String message,
                     Long clientId,
                     Long serviceId,
                     Long paymentId,
                     String requisite) {

        SystemLogEntity log = SystemLogEntity.builder()
                .operation(operation)
                .level(INFO)
                .message(message)
                .clientId(clientId)
                .serviceId(serviceId)
                .paymentId(paymentId)
                .requisite(requisite)
                .requestTime(OffsetDateTime.now())
                .build();

        enrich(log);
        truncateFields(log);
        repository.save(log);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void info(String operation, String message) {
        persistLog(operation, INFO, message, null, null);
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void warn(String operation, String message) {
        persistLog(operation, WARN, message, null, null);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void error(String operation, String message, Throwable ex) {
        persistLog(operation, ERROR, message,
                ex != null ? ex.getMessage() : null,
                ex != null ? stackTrace(ex) : null);
    }

    private void enrich(SystemLogEntity log) {
        log.setCorrelationId(CorrelationContext.get());
        if (log.getRequestTime() == null) {
            log.setRequestTime(OffsetDateTime.now());
        }
    }

    private void persistLog(String operation, String level, String message,
                            String errorMessage, String stackTrace) {
        SystemLogEntity log = SystemLogEntity.builder()
                .operation(operation)
                .level(level)
                .message(message)
                .errorMessage(errorMessage)
                .stackTrace(stackTrace)
                .requestTime(OffsetDateTime.now())
                .build();

        enrich(log);
        truncateFields(log);
        repository.save(log);
    }


    private void truncateFields(SystemLogEntity log) {
        log.setActor(truncate(log.getActor(), MAX_ACTOR_LENGTH));
        log.setMessage(truncate(log.getMessage(), MAX_MESSAGE_LENGTH));
        log.setStackTrace(truncate(log.getStackTrace(), MAX_STACK_TRACE_LENGTH));
        log.setErrorMessage(truncate(log.getErrorMessage(), MAX_ERROR_MESSAGE_LENGTH));
        log.setRequestBody(truncate(log.getRequestBody(), MAX_REQUEST_BODY_LENGTH));
        log.setResponseBody(truncate(log.getResponseBody(), MAX_RESPONSE_BODY_LENGTH));
        log.setRequestUrl(truncate(log.getRequestUrl(), MAX_REQUEST_URL_LENGTH));
    }

    private String truncate(String text, int maxLength) {
        if (text == null || maxLength <= 0) {
            return null;
        }
        if (text.length() > maxLength) {
            return text.substring(0, maxLength);
        }
        return text;
    }

    private static String stackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}