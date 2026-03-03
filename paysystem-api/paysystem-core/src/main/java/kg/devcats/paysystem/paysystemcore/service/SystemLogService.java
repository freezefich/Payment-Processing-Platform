package kg.devcats.paysystem.paysystemcore.service;

import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;

public interface SystemLogService {

    SystemLogEntity save(SystemLogEntity log);

    void info(String operation,
              String message,
              Long clientId,
              Long serviceId,
              Long paymentId,
              String requisite);

    void info(String operation, String message);

    void warn(String operation, String message);

    void error(String operation, String message, Throwable ex);
}
