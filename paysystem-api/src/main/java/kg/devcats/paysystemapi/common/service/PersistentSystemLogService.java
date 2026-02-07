package kg.devcats.paysystemapi.common.service;

import kg.devcats.paysystemapi.persistence.entity.SystemLogEntity;
import kg.devcats.paysystemapi.persistence.repository.SystemLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.OffsetDateTime;

@Service
public class PersistentSystemLogService implements SystemLogService {

    private final SystemLogRepository repository;

    public PersistentSystemLogService(SystemLogRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SystemLogEntity save(SystemLogEntity log) {
        if (log.getOperation() == null || log.getOperation().isBlank()) {
            throw new IllegalArgumentException("SystemLogEntity.operation must not be blank");
        }
        if (log.getLevel() == null || log.getLevel().isBlank()) {
            log.setLevel("INFO");
        }
        if (log.getRequestTime() == null) {
            log.setRequestTime(OffsetDateTime.now());
        }
        truncateFields(log);
        return repository.save(log);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void info(String operation, String message) {
        persistLog(operation, "INFO", message, null, null);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void warn(String operation, String message) {
        persistLog(operation, "WARN", message, null, null);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void error(String operation, String message, Throwable ex) {
        persistLog(operation, "ERROR", message,
            ex != null ? ex.getMessage() : null,
            ex != null ? stackTrace(ex) : null);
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

        truncateFields(log);
        repository.save(log);
    }


    private void truncateFields(SystemLogEntity log) {
        log.setActor(truncate(log.getActor(), 255));
        log.setMessage(truncate(log.getMessage(), 500));
        log.setStackTrace(truncate(log.getStackTrace(), 3000));
        log.setErrorMessage(truncate(log.getErrorMessage(), 500));
        log.setRequestBody(truncate(log.getRequestBody(), 2000));
        log.setResponseBody(truncate(log.getResponseBody(), 2000));
        log.setRequestUrl(truncate(log.getRequestUrl(), 500));
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private static String stackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}