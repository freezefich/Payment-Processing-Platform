package kg.devcats.paysystem.paysystemcore.persistence.repository;

import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLogEntity, Long> {

    List<SystemLogEntity> findAllByPaymentIdAndOperationOrderByRequestTimeAsc(
            Long paymentId,
            String operation
    );
}