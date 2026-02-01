package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {

    // Найти все сервисы, где enabled = true
    List<ServiceEntity> findAllByEnabledTrue();

    // Проверка существования по коду
    boolean existsByServiceCode(String serviceCode);
}