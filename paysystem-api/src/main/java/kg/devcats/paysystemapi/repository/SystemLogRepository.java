package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.SystemLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLogEntity, Long> {
}
