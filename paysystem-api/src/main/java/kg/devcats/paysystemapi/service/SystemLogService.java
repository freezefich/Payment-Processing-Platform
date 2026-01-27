package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.entity.SystemLogEntity;

public interface SystemLogService {

    SystemLogEntity save(SystemLogEntity log);

    void info(String operation, String message);

    void warn(String operation, String message);

    void error(String operation, String message, Throwable ex);
}
