package kg.devcats.paysystemapi.service.impl;

import kg.devcats.paysystemapi.entity.SystemLogEntity;
import kg.devcats.paysystemapi.repository.SystemLogRepository;
import kg.devcats.paysystemapi.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class SystemLogServiceImpl implements SystemLogService {

    private final SystemLogRepository repository;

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
        return repository.save(log);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void info(String operation, String message) {
        repository.save(SystemLogEntity.builder()
                .operation(operation)
                .level("INFO")
                .message(message)
                .requestTime(OffsetDateTime.now())
                .build());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void warn(String operation, String message) {
        repository.save(SystemLogEntity.builder()
                .operation(operation)
                .level("WARN")
                .message(message)
                .requestTime(OffsetDateTime.now())
                .build());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void error(String operation, String message, Throwable ex) {
        repository.save(SystemLogEntity.builder()
                .operation(operation)
                .level("ERROR")
                .message(message)
                .errorMessage(ex != null ? ex.getMessage() : null)
                .stackTrace(ex != null ? stackTrace(ex) : null)
                .requestTime(OffsetDateTime.now())
                .build());
    }

    private static String stackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
